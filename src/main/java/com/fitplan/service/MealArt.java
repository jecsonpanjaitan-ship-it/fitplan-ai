package com.fitplan.service;

import com.fitplan.domain.MealType;

import java.util.Map;

/**
 * Ilustrasi emoji per menu, dipakai sebagai gambar bawaan. Foto asli bisa dipakai dengan menaruh
 * file static/img/meals/{id resep}.jpg; template menampilkannya di atas ilustrasi ini.
 */
public final class MealArt {

    private static final Map<String, String> BY_ID = Map.ofEntries(
            Map.entry("oatmeal-pisang", "🥣🍌"),
            Map.entry("telur-orak-arik", "🍳🍞"),
            Map.entry("bubur-kacang-hijau", "🥣🥥"),
            Map.entry("smoothie-pisang", "🥤🍌"),
            Map.entry("telur-rebus-buah", "🥚🍊"),
            Map.entry("tempe-orek-sarapan", "🍚🥒"),
            Map.entry("nasi-ayam-panggang", "🍗🍚🥦"),
            Map.entry("gado-gado", "🥗🥜"),
            Map.entry("soto-ayam", "🍲🍗"),
            Map.entry("pecel-sayur", "🥬🥜"),
            Map.entry("nasi-tuna", "🍚🐟"),
            Map.entry("tahu-isi-sayur", "🍲🥕"),
            Map.entry("pepes-tahu", "🌿🥘"),
            Map.entry("ikan-bakar", "🐟🔥🍋"),
            Map.entry("tempe-orek-malam", "🍚🥕"),
            Map.entry("ayam-kukus-jahe", "🍗🥬"),
            Map.entry("sup-tahu-telur", "🍲🥚"),
            Map.entry("capcay-ayam", "🥘🥦"),
            Map.entry("yogurt-buah", "🥛🍇"),
            Map.entry("kacang-rebus", "🥜"),
            Map.entry("telur-rebus-snack", "🥚🥒"),
            Map.entry("pisang-selai", "🍌🥜"));

    private MealArt() {
    }

    public static String forRecipe(String id, MealType type) {
        String art = BY_ID.get(id);
        if (art != null) {
            return art;
        }
        return switch (type) {
            case BREAKFAST -> "🥣";
            case LUNCH -> "🍛";
            case DINNER -> "🍲";
            case SNACK -> "🍎";
        };
    }
}
