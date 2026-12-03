package com.fitplan.service;

import com.fitplan.domain.ShoppingCategory;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Logika murni: memecah teks bahan ("Dada ayam fillet 150 g") dan menentukan kelompok belanjanya. */
public final class IngredientParser {

    private static final Pattern PATTERN = Pattern.compile(
            "^(.*?)\\s+(\\d+(?:/\\d+)?(?:,\\d+)?)\\s*"
                    + "(g|kg|ml|sdm|sdt|siung|butir|buah|lembar|potong|kaleng|ruas|porsi|mangkuk|gelas|cup)?$");

    private static final List<String> SPICE = List.of("bawang", "kecap", "garam", "lada", "jahe", "kunyit", "serai",
            "cabai", "gula", "bumbu", "sambal", "jeruk nipis", "daun");
    /** Dicek lebih dulu agar tidak salah masuk kelompok lain (mis. "selai kacang tanpa gula"). */
    private static final List<String> OTHER_FIRST = List.of("selai", "susu", "yogurt", "santan", "kacang tanah", "madu");
    private static final List<String> PROTEIN = List.of("ayam", "telur", "tahu", "tempe", "ikan", "tuna");
    private static final List<String> VEGETABLE_FRUIT = List.of("brokoli", "wortel", "tomat", "pisang", "buah", "pepaya",
            "jeruk", "timun", "kangkung", "kol", "bayam", "buncis", "bok choy", "sayur", "tauge", "sawi", "kentang",
            "kacang panjang", "kemangi", "seledri", "lalapan");
    private static final List<String> GRAIN = List.of("nasi", "oat", "roti", "beras", "soun", "kacang hijau");

    private IngredientParser() {
    }

    /** {@code amount} null jika bahan tidak punya takaran (mis. "Garam secukupnya"). */
    public record Parsed(String name, Double amount, String unit) {
    }

    public static Parsed parse(String text) {
        String s = text.trim();
        Matcher m = PATTERN.matcher(s);
        if (!m.matches()) {
            return new Parsed(s, null, null);
        }
        String unit = m.group(3);
        return new Parsed(m.group(1).trim(), toNumber(m.group(2)), unit);
    }

    static double toNumber(String raw) {
        if (raw.contains("/")) {
            String[] parts = raw.split("/");
            return Double.parseDouble(parts[0]) / Double.parseDouble(parts[1]);
        }
        return Double.parseDouble(raw.replace(',', '.'));
    }

    public static ShoppingCategory categorize(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (containsAny(n, OTHER_FIRST)) {
            return ShoppingCategory.OTHER;
        }
        if (containsAny(n, SPICE)) {
            return ShoppingCategory.SPICE;
        }
        if (containsAny(n, PROTEIN)) {
            return ShoppingCategory.PROTEIN;
        }
        if (containsAny(n, VEGETABLE_FRUIT)) {
            return ShoppingCategory.VEGETABLE_FRUIT;
        }
        if (containsAny(n, GRAIN)) {
            return ShoppingCategory.GRAIN;
        }
        return ShoppingCategory.OTHER;
    }

    private static boolean containsAny(String text, List<String> keywords) {
        for (String k : keywords) {
            // Kata utuh, supaya "ayam" tidak cocok dengan "bayam".
            if (Pattern.compile("\\b" + Pattern.quote(k) + "\\b").matcher(text).find()) {
                return true;
            }
        }
        return false;
    }
}
