package com.fitplan.service;

import com.fitplan.domain.ActivityLevel;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.Goal;
import com.fitplan.domain.UserProfile;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RuleBasedPlanGenerator implements PlanGenerator {

    enum Kind {
        FULL("Full Body", "Seluruh tubuh", true),
        UPPER("Upper Body", "Dada, bahu, lengan", true),
        LOWER("Lower Body & Core", "Kaki, glute, perut", true),
        CARDIO_LIGHT("Kardio Ringan", "Jantung & stamina", false),
        CARDIO_INTERVAL("Kardio Interval", "Stamina", false);

        final String title;
        final String focus;
        final boolean strength;

        Kind(String title, String focus, boolean strength) {
            this.title = title;
            this.focus = focus;
            this.strength = strength;
        }
    }

    /** Hari latihan (1 = Senin ... 7 = Minggu) menurut jumlah sesi per minggu. */
    private static final Map<Integer, List<Integer>> TRAINING_DAYS = Map.of(
            1, List.of(3),
            2, List.of(1, 4),
            3, List.of(1, 3, 5),
            4, List.of(1, 2, 4, 6),
            5, List.of(1, 2, 3, 5, 6),
            6, List.of(1, 2, 3, 4, 5, 6),
            7, List.of(1, 2, 3, 4, 5, 6, 7));

    private static final Map<Goal, List<Kind>> SEQUENCES = Map.of(
            Goal.LOSE_WEIGHT, List.of(Kind.CARDIO_LIGHT, Kind.FULL, Kind.CARDIO_INTERVAL,
                    Kind.LOWER, Kind.CARDIO_LIGHT, Kind.UPPER),
            Goal.BUILD_MUSCLE, List.of(Kind.UPPER, Kind.LOWER, Kind.FULL,
                    Kind.UPPER, Kind.LOWER, Kind.CARDIO_LIGHT),
            Goal.FIT_ENERGETIC, List.of(Kind.FULL, Kind.CARDIO_LIGHT, Kind.UPPER,
                    Kind.CARDIO_INTERVAL, Kind.LOWER, Kind.FULL),
            Goal.MAINTAIN, List.of(Kind.FULL, Kind.CARDIO_LIGHT, Kind.LOWER,
                    Kind.UPPER, Kind.CARDIO_LIGHT, Kind.FULL));

    @Override
    public List<WorkoutEntry> generateWeek(WorkoutPlan plan, UserProfile profile) {
        int sessions = Math.max(1, Math.min(7, profile.sessionsOrDefault()));
        List<Integer> trainingDays = TRAINING_DAYS.get(sessions);
        Goal goal = profile.getGoal() == null ? Goal.MAINTAIN : profile.getGoal();
        List<Kind> sequence = SEQUENCES.get(goal);
        ActivityLevel activity = profile.getActivityLevel() == null ? ActivityLevel.LIGHT : profile.getActivityLevel();
        String level = activity.getWorkoutLevel();
        int minutes = profile.minutesOrDefault();
        String strengthEquipment = strengthEquipmentLabel(profile.getEquipment());

        List<WorkoutEntry> entries = new ArrayList<>(7);
        int trained = 0;
        for (int dow = 1; dow <= 7; dow++) {
            LocalDate date = plan.getWeekStart().plusDays(dow - 1L);
            if (trainingDays.contains(dow)) {
                Kind kind = sequence.get(trained % sequence.size());
                trained++;
                String title = kind.title + " " + level;
                String equipment = kind.strength ? strengthEquipment : Equipment.NONE.getLabel();
                entries.add(WorkoutEntry.workout(plan, date, title, level, minutes, kind.focus, equipment));
            } else {
                entries.add(WorkoutEntry.restDay(plan, date));
            }
        }
        return entries;
    }

    private static String strengthEquipmentLabel(Set<Equipment> owned) {
        if (owned.contains(Equipment.DUMBBELL)) {
            return Equipment.DUMBBELL.getLabel();
        }
        if (owned.contains(Equipment.BAND)) {
            return Equipment.BAND.getLabel();
        }
        return Equipment.NONE.getLabel();
    }
}
