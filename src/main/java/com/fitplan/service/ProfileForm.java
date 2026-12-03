package com.fitplan.service;

import com.fitplan.domain.ActivityLevel;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.Goal;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.EnumSet;
import java.util.Set;

/** Form Profil & Pengaturan. */
public class ProfileForm {

    @NotBlank(message = "Nama belum diisi.")
    @Size(max = 80, message = "Nama maksimal 80 karakter.")
    private String displayName;

    @NotNull(message = "Pilih tujuanmu.")
    private Goal goal;

    @NotNull(message = "Pilih tingkat aktivitasmu.")
    private ActivityLevel activityLevel;

    private Set<FoodPreference> foodPreferences = EnumSet.noneOf(FoodPreference.class);

    private Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);

    @NotNull(message = "Pilih jumlah sesi per minggu.")
    @Min(value = 1, message = "Minimal 1 sesi per minggu.")
    @Max(value = 7, message = "Maksimal 7 sesi per minggu.")
    private Integer sessionsPerWeek;

    @NotNull(message = "Pilih durasi latihan.")
    @Min(value = 10, message = "Minimal 10 menit.")
    @Max(value = 120, message = "Maksimal 120 menit.")
    private Integer minutesPerSession;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Goal getGoal() {
        return goal;
    }

    public void setGoal(Goal goal) {
        this.goal = goal;
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = activityLevel;
    }

    public Set<FoodPreference> getFoodPreferences() {
        return foodPreferences;
    }

    public void setFoodPreferences(Set<FoodPreference> foodPreferences) {
        this.foodPreferences = foodPreferences == null ? EnumSet.noneOf(FoodPreference.class) : foodPreferences;
    }

    public Set<Equipment> getEquipment() {
        return equipment;
    }

    public void setEquipment(Set<Equipment> equipment) {
        this.equipment = equipment == null ? EnumSet.noneOf(Equipment.class) : equipment;
    }

    public Integer getSessionsPerWeek() {
        return sessionsPerWeek;
    }

    public void setSessionsPerWeek(Integer sessionsPerWeek) {
        this.sessionsPerWeek = sessionsPerWeek;
    }

    public Integer getMinutesPerSession() {
        return minutesPerSession;
    }

    public void setMinutesPerSession(Integer minutesPerSession) {
        this.minutesPerSession = minutesPerSession;
    }
}
