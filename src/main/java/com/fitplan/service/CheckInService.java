package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.CheckIn;
import com.fitplan.domain.CheckInStatus;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;
import com.fitplan.repo.CheckInRepository;
import com.fitplan.repo.WorkoutEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CheckInService {

    private static final String[] DAY_LABELS = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final int SCORE_WINDOW_DAYS = 28;

    private final WorkoutEntryRepository entries;
    private final CheckInRepository checkIns;
    private final PlanService planService;

    public CheckInService(WorkoutEntryRepository entries, CheckInRepository checkIns, PlanService planService) {
        this.entries = entries;
        this.checkIns = checkIns;
        this.planService = planService;
    }

    /** Daftar hari minggu ini lengkap dengan status check-in. */
    @Transactional
    public List<EntryView> weekViews(AppUser user) {
        WorkoutPlan plan = planService.ensureCurrentPlan(user);
        LocalDate today = planService.today();
        List<WorkoutEntry> week = planService.entriesOf(plan);
        Map<Long, CheckIn> byEntry = checkInsByEntry(user, plan.getWeekStart(), plan.getWeekStart().plusDays(6));
        List<EntryView> views = new ArrayList<>(week.size());
        for (WorkoutEntry e : week) {
            views.add(toView(e, byEntry.get(e.getId()), today));
        }
        return views;
    }

    @Transactional(readOnly = true)
    public EntryView entryView(AppUser user, Long entryId) {
        WorkoutEntry entry = findOwnedEntry(user, entryId);
        CheckIn existing = checkIns.findByEntry(entry).orElse(null);
        return toView(entry, existing, planService.today());
    }

    /** Form awal: isi dari check-in yang sudah ada, atau default dari rencana. */
    @Transactional(readOnly = true)
    public CheckInForm formFor(AppUser user, Long entryId) {
        WorkoutEntry entry = findOwnedEntry(user, entryId);
        CheckInForm form = new CheckInForm();
        CheckIn existing = checkIns.findByEntry(entry).orElse(null);
        if (existing != null) {
            form.setStatus(existing.getStatus());
            form.setMinutes(existing.getMinutes());
            form.setFeeling(existing.getFeeling());
            form.setNote(existing.getNote());
        } else {
            form.setMinutes(entry.getMinutes());
        }
        return form;
    }

    /** Simpan atau perbarui check-in. Mengembalikan ringkasan terbaru. */
    @Transactional
    public ProgressSummary checkIn(AppUser user, Long entryId, CheckInForm form) {
        WorkoutEntry entry = findOwnedEntry(user, entryId);
        if (entry.isRest()) {
            throw new IllegalArgumentException("Hari istirahat tidak perlu check-in.");
        }
        if (entry.getDate().isAfter(planService.today())) {
            throw new IllegalArgumentException("Belum bisa check-in untuk hari yang belum tiba.");
        }
        Integer minutes = form.getMinutes();
        if (form.getStatus() != CheckInStatus.MISSED && minutes == null) {
            minutes = entry.getMinutes();
        }
        CheckIn checkIn = checkIns.findByEntry(entry).orElseGet(() -> new CheckIn(entry, user));
        checkIn.update(form.getStatus(), minutes, form.getFeeling(), form.getNote());
        checkIns.save(checkIn);
        return summary(user);
    }

    @Transactional(readOnly = true)
    public ProgressSummary summary(AppUser user) {
        LocalDate today = planService.today();
        LocalDate weekStart = PlanService.weekStartOf(today);
        LocalDate weekEnd = weekStart.plusDays(6);
        LocalDate from = today.minusDays(SCORE_WINDOW_DAYS - 1L);
        if (weekStart.isBefore(from)) {
            from = weekStart;
        }

        List<WorkoutEntry> range = entries.findByPlan_UserAndDateBetweenOrderByDate(user, from, weekEnd);
        Map<Long, CheckIn> byEntry = checkInsByEntry(user, from, weekEnd);

        LocalDate windowStart = today.minusDays(SCORE_WINDOW_DAYS - 1L);
        List<ConsistencyCalculator.Item> items = new ArrayList<>();
        int planned = 0;
        int done = 0;
        int minutes = 0;
        for (WorkoutEntry e : range) {
            if (e.isRest()) {
                continue;
            }
            CheckIn c = byEntry.get(e.getId());
            CheckInStatus status = c == null ? null : c.getStatus();
            if (!e.getDate().isBefore(windowStart)) {
                items.add(new ConsistencyCalculator.Item(e.getDate(), status));
            }
            if (!e.getDate().isBefore(weekStart) && !e.getDate().isAfter(weekEnd)) {
                planned++;
                if (status == CheckInStatus.DONE || status == CheckInStatus.PARTIAL) {
                    done++;
                    if (c.getMinutes() != null) {
                        minutes += c.getMinutes();
                    }
                }
            }
        }
        int counted = ConsistencyCalculator.countable(items, today);
        int score = ConsistencyCalculator.scorePercent(items, today);
        return new ProgressSummary(
                score,
                ConsistencyCalculator.level(score, counted),
                counted,
                ConsistencyCalculator.streak(items, today),
                done, planned, minutes);
    }

    @Transactional(readOnly = true)
    public List<CheckIn> recent(AppUser user) {
        return checkIns.findTop10ByUserOrderByEntry_DateDesc(user);
    }

    private WorkoutEntry findOwnedEntry(AppUser user, Long entryId) {
        return entries.findByIdAndPlan_User(entryId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Latihan tidak ditemukan."));
    }

    private Map<Long, CheckIn> checkInsByEntry(AppUser user, LocalDate from, LocalDate to) {
        Map<Long, CheckIn> map = new HashMap<>();
        for (CheckIn c : checkIns.findByUserAndEntry_DateBetween(user, from, to)) {
            map.put(c.getEntry().getId(), c);
        }
        return map;
    }

    private EntryView toView(WorkoutEntry e, CheckIn c, LocalDate today) {
        EntryStatus status = statusOf(e, c, today);
        boolean canCheckIn = !e.isRest() && !e.getDate().isAfter(today);
        return new EntryView(
                e.getId(), e.getDate(),
                DAY_LABELS[e.getDate().getDayOfWeek().getValue() - 1],
                e.getDate().getDayOfMonth(),
                e.isRest(), e.getTitle(), e.getLevel(), e.getMinutes(), e.getFocus(), e.getEquipment(),
                status, canCheckIn,
                c == null ? null : c.getStatus(),
                c == null ? null : c.getMinutes(),
                c == null ? null : c.getFeeling(),
                c == null ? null : c.getNote());
    }

    static EntryStatus statusOf(WorkoutEntry e, CheckIn c, LocalDate today) {
        if (e.isRest()) {
            return EntryStatus.REST;
        }
        if (c != null) {
            return switch (c.getStatus()) {
                case DONE -> EntryStatus.DONE;
                case PARTIAL -> EntryStatus.PARTIAL;
                case MISSED -> EntryStatus.MISSED;
            };
        }
        if (e.getDate().isBefore(today)) {
            return EntryStatus.OVERDUE;
        }
        return e.getDate().isEqual(today) ? EntryStatus.TODAY : EntryStatus.UPCOMING;
    }
}
