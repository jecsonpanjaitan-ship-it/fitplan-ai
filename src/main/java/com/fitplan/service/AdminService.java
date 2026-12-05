package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.CheckIn;
import com.fitplan.domain.CheckInStatus;
import com.fitplan.domain.Role;
import com.fitplan.domain.UserProfile;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.repo.CheckInRepository;
import com.fitplan.repo.UserProfileRepository;
import com.fitplan.repo.UserRepository;
import com.fitplan.repo.WorkoutEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Data baca-saja untuk admin: siapa yang terdaftar dan bagaimana progres mereka. Tidak mengubah apa pun. */
@Service
public class AdminService {

    private static final Duration ACTIVE_WINDOW = Duration.ofDays(7);
    private static final String[] DAY_LABELS = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    public record UserRow(AppUser user, String goal, ProgressSummary summary, Instant lastCheckIn, boolean active) {
    }

    public record Overview(int totalUsers, int onboarded, int activeThisWeek, List<UserRow> rows) {
    }

    public record WeekDay(String dayLabel, LocalDate date, String title, boolean rest, CheckInStatus status) {
    }

    public record Detail(AppUser user, UserProfile profile, List<String> foodPreferences, ProgressSummary summary,
                         List<WeekDay> week, List<CheckIn> recent, Instant lastCheckIn) {
    }

    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final CheckInRepository checkIns;
    private final WorkoutEntryRepository entries;
    private final CheckInService checkInService;
    private final PlanService planService;

    public AdminService(UserRepository users, UserProfileRepository profiles, CheckInRepository checkIns,
                        WorkoutEntryRepository entries, CheckInService checkInService, PlanService planService) {
        this.users = users;
        this.profiles = profiles;
        this.checkIns = checkIns;
        this.entries = entries;
        this.checkInService = checkInService;
        this.planService = planService;
    }

    @Transactional(readOnly = true)
    public Overview overview(String query) {
        List<AppUser> all = users.findByRoleOrderByCreatedAtDesc(Role.USER);
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        Instant threshold = Instant.now().minus(ACTIVE_WINDOW);
        int onboarded = 0;
        int active = 0;
        List<UserRow> rows = new java.util.ArrayList<>();
        for (AppUser u : all) {
            Instant last = checkIns.findFirstByUserOrderByUpdatedAtDesc(u).map(CheckIn::getUpdatedAt).orElse(null);
            boolean isActive = last != null && last.isAfter(threshold);
            if (u.isOnboardingDone()) {
                onboarded++;
            }
            if (isActive) {
                active++;
            }
            if (!q.isEmpty() && !u.getDisplayName().toLowerCase(Locale.ROOT).contains(q)
                    && !u.getEmail().toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            String goal = profiles.findByUser(u).map(p -> p.getGoal() == null ? "-" : p.getGoal().getLabel()).orElse("-");
            rows.add(new UserRow(u, goal, checkInService.summary(u), last, isActive));
        }
        return new Overview(all.size(), onboarded, active, rows);
    }

    @Transactional(readOnly = true)
    public Optional<Detail> detail(Long id) {
        return users.findById(id).filter(u -> u.getRole() == Role.USER).map(u -> {
            UserProfile profile = profiles.findByUser(u).orElse(null);
            List<String> prefs = profile == null ? List.of()
                    : profile.getFoodPreferences().stream().map(p -> p.getLabel()).sorted().toList();
            LocalDate weekStart = PlanService.weekStartOf(planService.today());
            List<WorkoutEntry> week = entries.findByPlan_UserAndDateBetweenOrderByDate(u, weekStart, weekStart.plusDays(6));
            Map<Long, CheckIn> byEntry = new HashMap<>();
            for (CheckIn c : checkIns.findByUserAndEntry_DateBetween(u, weekStart, weekStart.plusDays(6))) {
                byEntry.put(c.getEntry().getId(), c);
            }
            List<WeekDay> days = week.stream().map(e -> {
                CheckIn c = byEntry.get(e.getId());
                return new WeekDay(DAY_LABELS[e.getDate().getDayOfWeek().getValue() - 1], e.getDate(), e.getTitle(),
                        e.isRest(), c == null ? null : c.getStatus());
            }).toList();
            Instant last = checkIns.findFirstByUserOrderByUpdatedAtDesc(u).map(CheckIn::getUpdatedAt).orElse(null);
            return new Detail(u, profile, prefs, checkInService.summary(u), days, checkInService.recent(u), last);
        });
    }
}
