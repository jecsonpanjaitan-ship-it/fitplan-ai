package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.UserProfile;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;
import com.fitplan.repo.CheckInRepository;
import com.fitplan.repo.UserProfileRepository;
import com.fitplan.repo.WorkoutEntryRepository;
import com.fitplan.repo.WorkoutPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PlanService {

    private final WorkoutPlanRepository plans;
    private final WorkoutEntryRepository entries;
    private final UserProfileRepository profiles;
    private final PlanGenerator generator;
    private final CheckInRepository checkIns;
    private final Clock clock;

    public PlanService(WorkoutPlanRepository plans, WorkoutEntryRepository entries,
                       UserProfileRepository profiles, PlanGenerator generator,
                       CheckInRepository checkIns, Clock clock) {
        this.plans = plans;
        this.entries = entries;
        this.profiles = profiles;
        this.generator = generator;
        this.checkIns = checkIns;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public static LocalDate weekStartOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** Rencana minggu ini; dibuat otomatis dari profil jika belum ada. */
    @Transactional
    public WorkoutPlan ensureCurrentPlan(AppUser user) {
        LocalDate monday = weekStartOf(today());
        return plans.findByUserAndWeekStart(user, monday).orElseGet(() -> generate(user, monday));
    }

    @Transactional(readOnly = true)
    public List<WorkoutEntry> entriesOf(WorkoutPlan plan) {
        return entries.findByPlanOrderByDate(plan);
    }

    /**
     * Susun ulang latihan mulai hari ini dari profil terbaru. Hari yang sudah lewat dan hari yang
     * sudah di-check-in tidak diubah, jadi riwayat konsistensi aman.
     */
    @Transactional
    public int regenerateFromToday(AppUser user) {
        WorkoutPlan plan = ensureCurrentPlan(user);
        UserProfile profile = profiles.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil belum diisi, selesaikan onboarding dulu."));
        LocalDate today = today();
        Map<LocalDate, WorkoutEntry> existing = new HashMap<>();
        for (WorkoutEntry e : entries.findByPlanOrderByDate(plan)) {
            existing.put(e.getDate(), e);
        }
        List<WorkoutEntry> stale = new ArrayList<>();
        List<WorkoutEntry> fresh = new ArrayList<>();
        for (WorkoutEntry candidate : generator.generateWeek(plan, profile)) {
            if (candidate.getDate().isBefore(today)) {
                continue;
            }
            WorkoutEntry old = existing.get(candidate.getDate());
            if (old != null) {
                if (checkIns.findByEntry(old).isPresent()) {
                    continue;
                }
                stale.add(old);
            }
            fresh.add(candidate);
        }
        entries.deleteAllInBatch(stale);
        entries.saveAll(fresh);
        return fresh.size();
    }

    /** Ubah durasi latihan terdekat (mulai hari ini) yang belum di-check-in. Mengembalikan entri yang diubah. */
    @Transactional
    public Optional<WorkoutEntry> setNextWorkoutMinutes(AppUser user, int minutes) {
        WorkoutPlan plan = ensureCurrentPlan(user);
        LocalDate today = today();
        for (WorkoutEntry e : entries.findByPlanOrderByDate(plan)) {
            if (!e.isRest() && !e.getDate().isBefore(today) && checkIns.findByEntry(e).isEmpty()) {
                e.setMinutes(minutes);
                return Optional.of(e);
            }
        }
        return Optional.empty();
    }

    private WorkoutPlan generate(AppUser user, LocalDate monday) {
        UserProfile profile = profiles.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil belum diisi, selesaikan onboarding dulu."));
        WorkoutPlan plan = plans.save(new WorkoutPlan(user, monday));
        entries.saveAll(generator.generateWeek(plan, profile));
        return plan;
    }
}
