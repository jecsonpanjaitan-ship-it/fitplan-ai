package com.fitplan.service;

import com.fitplan.domain.ShoppingCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IngredientParserTest {

    @Test
    void parsesAmountAndUnit() {
        IngredientParser.Parsed p = IngredientParser.parse("Dada ayam fillet 150 g");
        assertEquals("Dada ayam fillet", p.name());
        assertEquals(150.0, p.amount());
        assertEquals("g", p.unit());
    }

    @Test
    void parsesFraction() {
        IngredientParser.Parsed p = IngredientParser.parse("Timun 1/2 buah");
        assertEquals("Timun", p.name());
        assertEquals(0.5, p.amount());
        assertEquals("buah", p.unit());
    }

    @Test
    void textWithoutAmountKeepsFullName() {
        IngredientParser.Parsed p = IngredientParser.parse("Garam secukupnya");
        assertEquals("Garam secukupnya", p.name());
        assertNull(p.amount());
    }

    @Test
    void categorizes() {
        assertEquals(ShoppingCategory.PROTEIN, IngredientParser.categorize("Dada ayam fillet"));
        assertEquals(ShoppingCategory.SPICE, IngredientParser.categorize("Bawang putih"));
        assertEquals(ShoppingCategory.SPICE, IngredientParser.categorize("Daun pisang"));
        assertEquals(ShoppingCategory.VEGETABLE_FRUIT, IngredientParser.categorize("Pisang"));
        assertEquals(ShoppingCategory.GRAIN, IngredientParser.categorize("Nasi merah matang"));
        assertEquals(ShoppingCategory.OTHER, IngredientParser.categorize("Yogurt plain"));
    }
}
