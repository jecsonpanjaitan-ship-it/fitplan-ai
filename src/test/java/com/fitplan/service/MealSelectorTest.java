package com.fitplan.service;

import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealType;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealSelectorTest {

    private final MealLibrary library = new MealLibrary();

    @Test
    void everyTypeHasEnoughVegetarianOptions() {
        Set<FoodPreference> veg = EnumSet.of(FoodPreference.VEGETARIAN);
        for (MealType type : MealType.values()) {
            List<Recipe> c = MealSelector.candidates(library, veg, type);
            assertTrue(c.size() >= 2, type + " kurang pilihan vegetarian");
            assertTrue(c.stream().allMatch(Recipe::vegetarian), "bukan vegetarian: " + type);
        }
    }

    @Test
    void neverEmptyForAnyPreferenceCombination() {
        for (FoodPreference a : FoodPreference.values()) {
            for (FoodPreference b : FoodPreference.values()) {
                for (MealType type : MealType.values()) {
                    assertFalse(MealSelector.candidates(library, EnumSet.of(a, b), type).isEmpty(), a + "+" + b + " " + type);
                }
            }
        }
    }

    @Test
    void budgetPrefersBudgetRecipes() {
        List<Recipe> c = MealSelector.candidates(library, EnumSet.of(FoodPreference.BUDGET), MealType.LUNCH);
        assertTrue(c.stream().allMatch(r -> r.tags().contains(FoodPreference.BUDGET)));
    }

    @Test
    void swapMovesToAnotherRecipe() {
        List<Recipe> c = MealSelector.candidates(library, EnumSet.noneOf(FoodPreference.class), MealType.DINNER);
        Recipe current = c.get(0);
        assertNotEquals(current.id(), MealSelector.next(c, current.id()).id());
    }

    @Test
    void swapWrapsAround() {
        List<Recipe> c = MealSelector.candidates(library, EnumSet.noneOf(FoodPreference.class), MealType.SNACK);
        assertEquals(c.get(0).id(), MealSelector.next(c, c.get(c.size() - 1).id()).id());
    }

    @Test
    void weekDoesNotRepeatSameBreakfastTwoDaysInARow() {
        List<Recipe> c = MealSelector.candidates(library, EnumSet.noneOf(FoodPreference.class), MealType.BREAKFAST);
        for (int day = 0; day < 6; day++) {
            assertNotEquals(MealSelector.pick(c, day, MealType.BREAKFAST).id(), MealSelector.pick(c, day + 1, MealType.BREAKFAST).id());
        }
    }
}
