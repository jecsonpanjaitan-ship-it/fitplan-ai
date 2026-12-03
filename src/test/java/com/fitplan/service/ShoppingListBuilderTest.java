package com.fitplan.service;

import com.fitplan.domain.FoodPreference;
import com.fitplan.domain.MealType;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShoppingListBuilderTest {

    private static Recipe recipe(String id, String... ingredients) {
        return new Recipe(id, id, MealType.LUNCH, 100, 1, 1, 1, 5,
                EnumSet.of(FoodPreference.HALAL), List.of(ingredients), List.of("langkah"));
    }

    @Test
    void sumsSameIngredientWithSameUnit() {
        List<ShoppingListBuilder.Line> lines = ShoppingListBuilder.build(List.of(
                recipe("a", "Telur 2 butir"), recipe("b", "Telur 3 butir")));
        assertEquals(1, lines.size());
        assertEquals("Telur 5 butir", lines.get(0).label());
    }

    @Test
    void convertsGramsToKilograms() {
        List<ShoppingListBuilder.Line> lines = ShoppingListBuilder.build(List.of(
                recipe("a", "Dada ayam 600 g"), recipe("b", "Dada ayam 600 g")));
        assertEquals("Dada ayam 1,2 kg", lines.get(0).label());
    }

    @Test
    void keepsItemsWithoutAmountOnce() {
        List<ShoppingListBuilder.Line> lines = ShoppingListBuilder.build(List.of(
                recipe("a", "Garam secukupnya"), recipe("b", "Garam secukupnya")));
        assertEquals(1, lines.size());
        assertEquals("Garam secukupnya", lines.get(0).label());
    }

    @Test
    void sortedByCategoryOrder() {
        List<ShoppingListBuilder.Line> lines = ShoppingListBuilder.build(List.of(
                recipe("a", "Kecap manis 1 sdm", "Dada ayam 100 g", "Brokoli 100 g")));
        assertTrue(lines.get(0).category().ordinal() <= lines.get(1).category().ordinal());
        assertEquals("Brokoli 100 g", lines.get(0).label());
    }
}
