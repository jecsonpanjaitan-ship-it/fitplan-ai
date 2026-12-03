package com.fitplan.domain;

/** Waktu makan dalam sehari, urut seperti tampil di layar. */
public enum MealType {
    BREAKFAST("Sarapan"),
    LUNCH("Makan siang"),
    DINNER("Makan malam"),
    SNACK("Camilan");

    private final String label;

    MealType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
