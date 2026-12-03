package com.fitplan.service;

import com.fitplan.domain.ActivityLevel;
import com.fitplan.domain.AppUser;
import com.fitplan.domain.Equipment;
import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.Goal;
import com.fitplan.domain.UserProfile;
import com.fitplan.repo.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Onboarding 5 langkah: tujuan, aktivitas, jadwal, alat, preferensi makanan. */
@Service
public class OnboardingService {

    public static final int TOTAL_STEPS = 5;

    public record Option(String value, String title, String description, boolean selected) {
    }

    public record StepView(int step, int total, String label, String title, String subtitle,
                           boolean multi, List<Option> options) {
        public boolean isFirst() {
            return step == 1;
        }

        public boolean isLast() {
            return step == total;
        }

        public int percent() {
            return step * 100 / total;
        }
    }

    /** Pilihan jadwal: nilai "hari:menit". */
    private static final Map<String, String[]> SCHEDULES = new java.util.LinkedHashMap<>();

    static {
        SCHEDULES.put("2:20", new String[]{"2 hari · 20 menit", "Ringan dan singkat, cocok untuk memulai."});
        SCHEDULES.put("4:30", new String[]{"4 hari · 30 menit", "Seimbang untuk pemula."});
        SCHEDULES.put("5:45", new String[]{"5 hari · 45 menit", "Cukup untuk latihan kekuatan dan kardio."});
        SCHEDULES.put("6:60", new String[]{"6 hari · 60 menit", "Untuk yang sudah terbiasa berolahraga."});
    }

    private final UserProfileRepository profiles;
    private final UserService userService;
    private final PlanService planService;

    public OnboardingService(UserProfileRepository profiles, UserService userService, PlanService planService) {
        this.profiles = profiles;
        this.userService = userService;
        this.planService = planService;
    }

    @Transactional(readOnly = true)
    public StepView view(AppUser user, int step) {
        UserProfile p = profiles.findByUser(user).orElse(null);
        return switch (step) {
            case 1 -> new StepView(1, TOTAL_STEPS, "Tujuan", "Apa tujuan utamamu?",
                    "Pilih satu yang paling penting. Kamu bisa mengubahnya kapan saja.", false,
                    enumOptions(Goal.values(), p == null ? Set.of() : single(p.getGoal())));
            case 2 -> new StepView(2, TOTAL_STEPS, "Tingkat aktivitas", "Seberapa aktif kamu sehari-hari?",
                    "Pilih yang paling mendekati. Kamu bisa mengubahnya kapan saja.", false,
                    enumOptions(ActivityLevel.values(), p == null ? Set.of() : single(p.getActivityLevel())));
            case 3 -> new StepView(3, TOTAL_STEPS, "Jadwal latihan", "Seberapa sering kamu bisa berlatih?",
                    "Pilih hari dan durasi per sesi yang paling realistis.", false, scheduleOptions(p));
            case 4 -> new StepView(4, TOTAL_STEPS, "Alat yang tersedia", "Alat apa yang kamu punya?",
                    "Pilih semua yang tersedia. Tanpa alat pun tidak masalah.", true,
                    enumOptions(Equipment.values(), p == null ? Set.of() : p.getEquipment()));
            case 5 -> new StepView(5, TOTAL_STEPS, "Preferensi makanan", "Ada preferensi makanan?",
                    "Pilih semua yang sesuai. Menu disusun mengikuti pilihanmu.", true,
                    enumOptions(FoodPreference.values(), p == null ? Set.of() : p.getFoodPreferences()));
            default -> throw new IllegalArgumentException("Langkah tidak dikenal: " + step);
        };
    }

    /**
     * Simpan pilihan satu langkah.
     *
     * @return pesan error jika pilihan tidak valid, kosong jika berhasil
     */
    @Transactional
    public Optional<String> apply(AppUser user, int step, List<String> choice) {
        List<String> values = choice == null ? List.of() : choice;
        UserProfile p = profiles.findByUser(user).orElseGet(() -> new UserProfile(user));
        try {
            switch (step) {
                case 1 -> p.setGoal(Goal.valueOf(requireOne(values)));
                case 2 -> p.setActivityLevel(ActivityLevel.valueOf(requireOne(values)));
                case 3 -> {
                    String key = requireOne(values);
                    if (!SCHEDULES.containsKey(key)) {
                        throw new IllegalArgumentException("Pilihan tidak valid.");
                    }
                    String[] parts = key.split(":");
                    p.setSessionsPerWeek(Integer.parseInt(parts[0]));
                    p.setMinutesPerSession(Integer.parseInt(parts[1]));
                }
                case 4 -> {
                    if (values.isEmpty()) {
                        throw new IllegalArgumentException("Pilih minimal satu. Pilih \"Tanpa alat\" jika tidak punya.");
                    }
                    Set<Equipment> set = EnumSet.noneOf(Equipment.class);
                    values.forEach(v -> set.add(Equipment.valueOf(v)));
                    p.setEquipment(set);
                }
                case 5 -> {
                    Set<FoodPreference> set = EnumSet.noneOf(FoodPreference.class);
                    values.forEach(v -> set.add(FoodPreference.valueOf(v)));
                    p.setFoodPreferences(set);
                }
                default -> throw new IllegalArgumentException("Langkah tidak dikenal.");
            }
        } catch (IllegalArgumentException ex) {
            return Optional.of(ex.getMessage() != null && !ex.getMessage().startsWith("No enum constant")
                    ? ex.getMessage() : "Pilihan tidak valid.");
        }
        profiles.save(p);
        return Optional.empty();
    }

    /** Selesaikan onboarding: tandai selesai dan buat rencana minggu ini. */
    @Transactional
    public void finish(AppUser user) {
        userService.markOnboardingDone(user);
        planService.ensureCurrentPlan(user);
    }

    private static String requireOne(List<String> values) {
        if (values.size() != 1) {
            throw new IllegalArgumentException("Pilih salah satu dulu ya.");
        }
        return values.get(0);
    }

    private static <E> Set<E> single(E value) {
        return value == null ? Set.of() : Set.of(value);
    }

    private List<Option> scheduleOptions(UserProfile p) {
        String current = p == null || p.getSessionsPerWeek() == null || p.getMinutesPerSession() == null
                ? null : p.getSessionsPerWeek() + ":" + p.getMinutesPerSession();
        List<Option> out = new ArrayList<>();
        SCHEDULES.forEach((key, text) -> out.add(new Option(key, text[0], text[1], key.equals(current))));
        return out;
    }

    private static <E extends Enum<E>> List<Option> enumOptions(E[] values, Set<? extends Enum<?>> selected) {
        List<Option> out = new ArrayList<>();
        for (E e : values) {
            String label;
            String desc;
            if (e instanceof Goal g) {
                label = g.getLabel();
                desc = g.getDescription();
            } else if (e instanceof ActivityLevel a) {
                label = a.getLabel();
                desc = a.getDescription();
            } else if (e instanceof Equipment q) {
                label = q.getLabel();
                desc = q.getDescription();
            } else if (e instanceof FoodPreference f) {
                label = f.getLabel();
                desc = f.getDescription();
            } else {
                label = e.name();
                desc = "";
            }
            out.add(new Option(e.name(), label, desc, selected.contains(e)));
        }
        return out;
    }
}
