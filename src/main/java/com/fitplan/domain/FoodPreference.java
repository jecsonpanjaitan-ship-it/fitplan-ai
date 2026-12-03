package com.fitplan.domain;

public enum FoodPreference {
    HALAL("Halal", "Semua menu memakai bahan halal."),
    VEGETARIAN("Vegetarian", "Tanpa daging, tetap cukup protein."),
    BUDGET("Budget hemat", "Bahan murah dan mudah ditemukan."),
    HIGH_PROTEIN("High protein", "Menu lebih tinggi protein untuk pemulihan otot.");

    private final String label;
    private final String description;

    FoodPreference(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
