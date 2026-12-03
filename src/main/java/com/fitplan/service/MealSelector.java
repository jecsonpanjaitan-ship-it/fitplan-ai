package com.fitplan.service;

import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealType;

import java.util.List;
import java.util.Set;

/**
 * Logika murni pemilihan menu: menentukan resep yang cocok dengan preferensi makan.
 * <ul>
 *   <li>Vegetarian: hanya resep vegetarian.</li>
 *   <li>Budget hemat / High protein: dipilih resep yang bertanda itu; jika tidak ada yang cocok,
 *       dipakai semua resep yang lolos aturan vegetarian.</li>
 * </ul>
 */
public final class MealSelector {

    private MealSelector() {
    }

    public static List<Recipe> candidates(MealLibrary library, Set<FoodPreference> prefs, MealType type) {
        List<Recipe> eligible = library.all(type).stream()
                .filter(r -> !prefs.contains(FoodPreference.VEGETARIAN) || r.vegetarian())
                .toList();

        List<Recipe> strict = eligible.stream()
                .filter(r -> !prefs.contains(FoodPreference.BUDGET) || r.tags().contains(FoodPreference.BUDGET))
                .filter(r -> !prefs.contains(FoodPreference.HIGH_PROTEIN) || r.tags().contains(FoodPreference.HIGH_PROTEIN))
                .toList();
        if (!strict.isEmpty()) {
            return strict;
        }

        List<Recipe> loose = eligible.stream()
                .filter(r -> (prefs.contains(FoodPreference.BUDGET) && r.tags().contains(FoodPreference.BUDGET))
                        || (prefs.contains(FoodPreference.HIGH_PROTEIN) && r.tags().contains(FoodPreference.HIGH_PROTEIN)))
                .toList();
        return loose.isEmpty() ? eligible : loose;
    }

    /** Resep untuk hari ke-{@code dayIndex} (0 = Senin); bergilir agar tidak monoton. */
    public static Recipe pick(List<Recipe> candidates, int dayIndex, MealType type) {
        int offset = type.ordinal();
        return candidates.get(Math.floorMod(dayIndex + offset, candidates.size()));
    }

    /** Resep pengganti: kandidat berikutnya setelah {@code currentId}. */
    public static Recipe next(List<Recipe> candidates, String currentId) {
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i).id().equals(currentId)) {
                return candidates.get((i + 1) % candidates.size());
            }
        }
        return candidates.get(0);
    }
}
