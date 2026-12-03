package com.fitplan.service;

import com.fitplan.domain.ShoppingCategory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Logika murni: menggabungkan bahan dari banyak resep menjadi satu daftar belanja. */
public final class ShoppingListBuilder {

    private ShoppingListBuilder() {
    }

    public record Line(String label, ShoppingCategory category) {
    }

    private static final class Acc {
        final String name;
        final String unit;
        Double amount;

        Acc(String name, String unit, Double amount) {
            this.name = name;
            this.unit = unit;
            this.amount = amount;
        }
    }

    public static List<Line> build(List<Recipe> recipes) {
        Map<String, Acc> merged = new LinkedHashMap<>();
        for (Recipe recipe : recipes) {
            for (String text : recipe.ingredients()) {
                IngredientParser.Parsed p = IngredientParser.parse(text);
                String key = p.name().toLowerCase(Locale.ROOT) + "|" + (p.unit() == null ? "" : p.unit());
                Acc acc = merged.get(key);
                if (acc == null) {
                    merged.put(key, new Acc(p.name(), p.unit(), p.amount()));
                } else if (p.amount() != null) {
                    acc.amount = (acc.amount == null ? 0 : acc.amount) + p.amount();
                }
            }
        }
        List<Line> lines = new ArrayList<>(merged.size());
        for (Acc acc : merged.values()) {
            lines.add(new Line(label(acc), IngredientParser.categorize(acc.name)));
        }
        lines.sort(Comparator.comparing((Line l) -> l.category().ordinal()).thenComparing(Line::label));
        return lines;
    }

    static String label(Acc acc) {
        if (acc.amount == null) {
            return acc.name;
        }
        double amount = acc.amount;
        String unit = acc.unit;
        if ("g".equals(unit) && amount >= 1000) {
            amount /= 1000;
            unit = "kg";
        }
        return acc.name + " " + format(amount) + (unit == null ? "" : " " + unit);
    }

    static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.05) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.forLanguageTag("id-ID"), "%.1f", value);
    }
}
