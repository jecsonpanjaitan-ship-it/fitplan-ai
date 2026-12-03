package com.fitplan.domain;

public enum Goal {
    LOSE_WEIGHT("Menurunkan berat badan", "Bakar kalori lewat latihan rutin dan menu seimbang."),
    FIT_ENERGETIC("Lebih bugar dan bertenaga", "Tingkatkan stamina agar aktivitas harian terasa ringan."),
    BUILD_MUSCLE("Membentuk otot", "Latihan kekuatan bertahap untuk menambah massa otot."),
    MAINTAIN("Menjaga pola hidup sehat", "Bergerak dan makan lebih teratur, tanpa target berat.");

    private final String label;
    private final String description;

    Goal(String label, String description) {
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
