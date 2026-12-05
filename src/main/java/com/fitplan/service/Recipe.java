package com.fitplan.service;

import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealType;

import java.util.List;
import java.util.Set;

/** Resep dalam pustaka menu. Nilai gizi adalah perkiraan per 1 porsi. */
public record Recipe(
        String id,
        String name,
        MealType type,
        int kcal,
        int protein,
        int carbs,
        int fat,
        int minutes,
        Set<FoodPreference> tags,
        List<String> ingredients,
        List<String> steps) {

    public boolean vegetarian() {
        return tags.contains(FoodPreference.VEGETARIAN);
    }

    /** Ilustrasi emoji untuk menu ini. */
    public String art() {
        return MealArt.forRecipe(id, type);
    }
}
