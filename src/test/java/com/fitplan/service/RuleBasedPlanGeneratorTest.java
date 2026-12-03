package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.Goal;
import com.fitplan.domain.UserProfile;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleBasedPlanGeneratorTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 16);
    private final RuleBasedPlanGenerator generator = new RuleBasedPlanGenerator();

    private List<WorkoutEntry> generate(int sessions, Equipment... equipment) {
        AppUser user = new AppUser("ayu@email.com", "hash", "Ayu");
        UserProfile profile = new UserProfile(user);
        profile.setGoal(Goal.BUILD_MUSCLE);
        profile.setSessionsPerWeek(sessions);
        profile.setMinutesPerSession(45);
        profile.setEquipment(equipment.length == 0
                ? EnumSet.noneOf(Equipment.class) : EnumSet.copyOf(List.of(equipment)));
        return generator.generateWeek(new WorkoutPlan(user, MONDAY), profile);
    }

    @Test
    void alwaysSevenDaysMondayToSunday() {
        List<WorkoutEntry> entries = generate(3);
        assertEquals(7, entries.size());
        assertEquals(DayOfWeek.MONDAY, entries.get(0).getDate().getDayOfWeek());
        assertEquals(DayOfWeek.SUNDAY, entries.get(6).getDate().getDayOfWeek());
    }

    @Test
    void trainingDaysMatchSessionsPerWeek() {
        for (int s = 1; s <= 7; s++) {
            long workouts = generate(s).stream().filter(e -> !e.isRest()).count();
            assertEquals(s, workouts, "sesi=" + s);
        }
    }

    @Test
    void restDaysHaveNoMinutes() {
        generate(3).stream().filter(WorkoutEntry::isRest)
                .forEach(e -> assertTrue(e.getMinutes() == null || e.getMinutes() == 0));
    }

    @Test
    void workoutUsesProfileMinutes() {
        generate(3).stream().filter(e -> !e.isRest())
                .forEach(e -> assertEquals(45, e.getMinutes()));
    }

    @Test
    void equipmentLabelPrefersDumbbell() {
        String label = generate(1, Equipment.DUMBBELL, Equipment.BAND).stream()
                .filter(e -> !e.isRest()).findFirst().orElseThrow().getEquipment();
        assertEquals(Equipment.DUMBBELL.getLabel(), label);
    }
}
