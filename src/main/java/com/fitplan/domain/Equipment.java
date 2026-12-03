package com.fitplan.domain;

public enum Equipment {
    NONE("Tanpa alat", "Cukup berat badan sendiri, bisa di mana saja."),
    DUMBBELL("Dumbbell", "Untuk latihan kekuatan di rumah."),
    BAND("Resistance band", "Ringan, mudah dibawa, ramah sendi."),
    MAT("Matras", "Untuk peregangan dan latihan lantai.");

    private final String label;
    private final String description;

    Equipment(String label, String description) {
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
