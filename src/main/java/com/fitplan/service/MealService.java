package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealEntry;
import com.fitplan.domain.MealPlan;
import com.fitplan.domain.MealType;
import com.fitplan.domain.UserProfile;
import com.fitplan.repo.MealEntryRepository;
import com.fitplan.repo.MealPlanRepository;
import com.fitplan.repo.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class MealService {

    private static final String[] DAY_LABELS = {"SEN", "SEL", "RAB", "KAM", "JUM", "SAB", "MIN"};

    /** Satu menu siap tampil. */
    public record MealItem(Long entryId, MealType type, Recipe recipe) {
    }

    /** Menu satu hari. */
    public record DayMeals(LocalDate date, String dayLabel, int dayOfMonth, boolean today, List<MealItem> meals) {
    }

    private final MealPlanRepository plans;
    private final MealEntryRepository entries;
    private final UserProfileRepository profiles;
    private final MealLibrary library;
    private final PlanService planService;

    public MealService(MealPlanRepository plans, MealEntryRepository entries, UserProfileRepository profiles,
                       MealLibrary library, PlanService planService) {
        this.plans = plans;
        this.entries = entries;
        this.profiles = profiles;
        this.library = library;
        this.planService = planService;
    }

    /** Preferensi makan pengguna (untuk ditampilkan sebagai chip). */
    @Transactional(readOnly = true)
    public Set<FoodPreference> preferences(AppUser user) {
        return profiles.findByUser(user).map(UserProfile::getFoodPreferences)
                .map(p -> p.isEmpty() ? EnumSet.noneOf(FoodPreference.class) : EnumSet.copyOf(p))
                .orElseGet(() -> EnumSet.noneOf(FoodPreference.class));
    }

    /** Menu satu minggu penuh, dibuat otomatis jika belum ada. */
    @Transactional
    public List<DayMeals> week(AppUser user) {
        MealPlan plan = ensureCurrentPlan(user);
        LocalDate today = planService.today();
        List<MealEntry> all = entries.findByPlanOrderByDate(plan);
        List<DayMeals> days = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate date = plan.getWeekStart().plusDays(i);
            List<MealItem> meals = all.stream()
                    .filter(e -> e.getDate().equals(date))
                    .sorted(Comparator.comparing(MealEntry::getMealType))
                    .map(this::toItem)
                    .toList();
            days.add(new DayMeals(date, DAY_LABELS[i], date.getDayOfMonth(), date.equals(today), meals));
        }
        return days;
    }

    @Transactional(readOnly = true)
    public MealItem item(AppUser user, Long entryId) {
        return toItem(findOwned(user, entryId));
    }

    /** Ganti menu dengan kandidat berikutnya yang cocok dengan preferensi. */
    @Transactional
    public MealItem swap(AppUser user, Long entryId) {
        MealEntry entry = findOwned(user, entryId);
        List<Recipe> candidates = MealSelector.candidates(library, preferences(user), entry.getMealType());
        entry.setRecipeId(MealSelector.next(candidates, entry.getRecipeId()).id());
        return toItem(entries.save(entry));
    }

    private MealPlan ensureCurrentPlan(AppUser user) {
        LocalDate monday = PlanService.weekStartOf(planService.today());
        return plans.findByUserAndWeekStart(user, monday).orElseGet(() -> generate(user, monday));
    }

    private MealPlan generate(AppUser user, LocalDate monday) {
        MealPlan plan = plans.save(new MealPlan(user, monday));
        fill(plan, user, monday);
        return plan;
    }

    /** Buat menu untuk hari-hari mulai {@code from} sampai akhir minggu. */
    private int fill(MealPlan plan, AppUser user, LocalDate from) {
        Set<FoodPreference> prefs = preferences(user);
        List<MealEntry> created = new ArrayList<>(28);
        for (MealType type : MealType.values()) {
            List<Recipe> candidates = MealSelector.candidates(library, prefs, type);
            for (int day = 0; day < 7; day++) {
                LocalDate date = plan.getWeekStart().plusDays(day);
                if (date.isBefore(from)) {
                    continue;
                }
                created.add(new MealEntry(plan, date, type, MealSelector.pick(candidates, day, type).id()));
            }
        }
        entries.saveAll(created);
        return created.size();
    }

    /** Semua resep yang terjadwal minggu ini (satu per entri), untuk daftar belanja. */
    @Transactional
    public List<Recipe> weekRecipes(AppUser user) {
        MealPlan plan = ensureCurrentPlan(user);
        return entries.findByPlanOrderByDate(plan).stream().map(e -> toItem(e).recipe()).toList();
    }

    /** Susun ulang menu mulai hari ini sesuai preferensi terbaru. */
    @Transactional
    public int regenerate(AppUser user) {
        MealPlan plan = ensureCurrentPlan(user);
        LocalDate today = planService.today();
        List<MealEntry> stale = entries.findByPlanOrderByDate(plan).stream()
                .filter(e -> !e.getDate().isBefore(today))
                .toList();
        entries.deleteAllInBatch(stale);
        return fill(plan, user, today);
    }

    private MealEntry findOwned(AppUser user, Long entryId) {
        return entries.findByIdAndPlan_User(entryId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu tidak ditemukan."));
    }

    private MealItem toItem(MealEntry e) {
        Recipe recipe = library.find(e.getRecipeId())
                .orElseThrow(() -> new IllegalStateException("Resep tidak ada: " + e.getRecipeId()));
        return new MealItem(e.getId(), e.getMealType(), recipe);
    }
}
