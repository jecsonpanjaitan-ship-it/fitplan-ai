package com.fitplan.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.EnumSet;
import java.util.Set;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    public static final int DEFAULT_SESSIONS_PER_WEEK = 3;
    public static final int DEFAULT_MINUTES_PER_SESSION = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    private Goal goal;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_level")
    private ActivityLevel activityLevel;

    @Column(name = "sessions_per_week")
    private Integer sessionsPerWeek;

    @Column(name = "minutes_per_session")
    private Integer minutesPerSession;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profile_equipment", joinColumns = @JoinColumn(name = "profile_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "equipment")
    private Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "profile_food_preferences", joinColumns = @JoinColumn(name = "profile_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "preference")
    private Set<FoodPreference> foodPreferences = EnumSet.noneOf(FoodPreference.class);

    protected UserProfile() {
    }

    public UserProfile(AppUser user) {
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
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

    public Set<Equipment> getEquipment() {
        return equipment;
    }

    public void setEquipment(Set<Equipment> equipment) {
        this.equipment.clear();
        this.equipment.addAll(equipment);
    }

    public Set<FoodPreference> getFoodPreferences() {
        return foodPreferences;
    }

    public void setFoodPreferences(Set<FoodPreference> foodPreferences) {
        this.foodPreferences.clear();
        this.foodPreferences.addAll(foodPreferences);
    }

    public int sessionsOrDefault() {
        return sessionsPerWeek == null ? DEFAULT_SESSIONS_PER_WEEK : sessionsPerWeek;
    }

    public int minutesOrDefault() {
        return minutesPerSession == null ? DEFAULT_MINUTES_PER_SESSION : minutesPerSession;
    }
}
