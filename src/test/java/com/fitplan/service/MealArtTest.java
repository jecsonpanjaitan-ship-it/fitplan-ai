package com.fitplan.service;

import com.fitplan.domain.MealType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class MealArtTest {

    @Test
    void knownRecipeHasItsOwnArt() {
        assertEquals("🍚🐟", MealArt.forRecipe("nasi-tuna", MealType.LUNCH));
    }

    @Test
    void unknownRecipeFallsBackByMealType() {
        for (MealType type : MealType.values()) {
            assertFalse(MealArt.forRecipe("tidak-ada", type).isBlank());
        }
    }

    @Test
    void everyLibraryRecipeHasArt() {
        MealLibrary library = new MealLibrary();
        for (MealType type : MealType.values()) {
            for (Recipe r : library.all(type)) {
                assertFalse(r.art().isBlank(), r.id());
            }
        }
    }
}
