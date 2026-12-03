package com.fitplan.domain;

public enum Feeling {
    EASY("Mudah"),
    JUST_RIGHT("Pas"),
    HARD("Berat");

    private final String label;

    Feeling(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
