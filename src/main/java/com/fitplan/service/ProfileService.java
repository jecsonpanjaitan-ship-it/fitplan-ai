package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.UserProfile;
import com.fitplan.repo.ChatMessageRepository;
import com.fitplan.repo.CheckInRepository;
import com.fitplan.repo.MealEntryRepository;
import com.fitplan.repo.MealPlanRepository;
import com.fitplan.repo.ShoppingItemRepository;
import com.fitplan.repo.UserProfileRepository;
import com.fitplan.repo.WorkoutEntryRepository;
import com.fitplan.repo.WorkoutPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;

@Service
public class ProfileService {

    private final UserProfileRepository profiles;
    private final UserService userService;
    private final PlanService planService;
    private final MealService mealService;
    private final ShoppingService shoppingService;
    private final CheckInRepository checkIns;
    private final WorkoutEntryRepository workoutEntries;
    private final WorkoutPlanRepository workoutPlans;
    private final MealEntryRepository mealEntries;
    private final MealPlanRepository mealPlans;
    private final ShoppingItemRepository shoppingItems;
    private final ChatMessageRepository chatMessages;

    public ProfileService(UserProfileRepository profiles, UserService userService, PlanService planService,
                          MealService mealService, ShoppingService shoppingService, CheckInRepository checkIns,
                          WorkoutEntryRepository workoutEntries, WorkoutPlanRepository workoutPlans,
                          MealEntryRepository mealEntries, MealPlanRepository mealPlans,
                          ShoppingItemRepository shoppingItems, ChatMessageRepository chatMessages) {
        this.profiles = profiles;
        this.userService = userService;
        this.planService = planService;
        this.mealService = mealService;
        this.shoppingService = shoppingService;
        this.checkIns = checkIns;
        this.workoutEntries = workoutEntries;
        this.workoutPlans = workoutPlans;
        this.mealEntries = mealEntries;
        this.mealPlans = mealPlans;
        this.shoppingItems = shoppingItems;
        this.chatMessages = chatMessages;
    }

    @Transactional(readOnly = true)
    public ProfileForm formFor(AppUser user) {
        UserProfile p = profiles.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil belum diisi."));
        ProfileForm form = new ProfileForm();
        form.setDisplayName(user.getDisplayName());
        form.setGoal(p.getGoal());
        form.setActivityLevel(p.getActivityLevel());
        form.setSessionsPerWeek(p.sessionsOrDefault());
        form.setMinutesPerSession(p.minutesOrDefault());
        form.setFoodPreferences(p.getFoodPreferences().isEmpty()
                ? EnumSet.noneOf(FoodPreference.class) : EnumSet.copyOf(p.getFoodPreferences()));
        form.setEquipment(p.getEquipment().isEmpty()
                ? EnumSet.noneOf(Equipment.class) : EnumSet.copyOf(p.getEquipment()));
        return form;
    }

    @Transactional(readOnly = true)
    public String levelLabel(AppUser user) {
        return profiles.findByUser(user)
                .map(p -> p.getActivityLevel() == null ? "Pemula" : p.getActivityLevel().getWorkoutLevel())
                .orElse("Pemula");
    }

    @Transactional
    public void save(AppUser user, ProfileForm form) {
        UserProfile p = profiles.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil belum diisi."));
        p.setGoal(form.getGoal());
        p.setActivityLevel(form.getActivityLevel());
        p.setSessionsPerWeek(form.getSessionsPerWeek());
        p.setMinutesPerSession(form.getMinutesPerSession());
        p.setFoodPreferences(form.getFoodPreferences());
        p.setEquipment(form.getEquipment());
        userService.updateDisplayName(user, form.getDisplayName());
    }

    /** Aktifkan satu preferensi makan (mis. vegetarian) lalu susun ulang menu dan daftar belanja. */
    @Transactional
    public void enableFoodPreference(AppUser user, FoodPreference preference) {
        UserProfile p = profiles.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("Profil belum diisi."));
        EnumSet<FoodPreference> updated = p.getFoodPreferences().isEmpty()
                ? EnumSet.noneOf(FoodPreference.class) : EnumSet.copyOf(p.getFoodPreferences());
        updated.add(preference);
        p.setFoodPreferences(updated);
        mealService.regenerate(user);
        shoppingService.regenerate(user);
    }

    /** Hasil pembaruan rencana. Angka 0 juga berlaku untuk bagian yang tidak dipilih. */
    public record RegenerateResult(int workoutDays, int meals, int shoppingItems) {
    }

    /**
     * Terapkan profil terbaru ke bagian rencana yang dipilih (mulai hari ini). Latihan yang sudah lewat
     * atau sudah di-check-in tidak diubah.
     */
    @Transactional
    public RegenerateResult regeneratePlans(AppUser user, boolean workouts, boolean meals, boolean shopping) {
        int workoutDays = workouts ? planService.regenerateFromToday(user) : 0;
        int mealCount = meals ? mealService.regenerate(user) : 0;
        int shoppingCount = shopping ? shoppingService.regenerate(user) : 0;
        return new RegenerateResult(workoutDays, mealCount, shoppingCount);
    }

    /** Hapus akun beserta seluruh datanya. Urutan penting karena ada foreign key. */
    @Transactional
    public void deleteAccount(AppUser user) {
        chatMessages.deleteByUser(user);
        checkIns.deleteByUser(user);
        workoutEntries.deleteByPlan_User(user);
        workoutPlans.deleteByUser(user);
        mealEntries.deleteByPlan_User(user);
        mealPlans.deleteByUser(user);
        shoppingItems.deleteByUser(user);
        profiles.deleteByUser(user);
        userService.delete(user);
    }
}
