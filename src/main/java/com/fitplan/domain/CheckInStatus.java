package com.fitplan.domain;

public enum CheckInStatus {
    DONE("Selesai penuh", "Semua set selesai", 1.0),
    PARTIAL("Sebagian", "Sebagian set selesai", 0.5),
    MISSED("Terlewat", "Tidak latihan", 0.0);

    private final String label;
    private final String description;
    private final double weight;

    CheckInStatus(String label, String description, double weight) {
        this.label = label;
        this.description = description;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    /** Bobot untuk skor konsistensi: penuh 1, sebagian 0,5, terlewat 0. */
    public double getWeight() {
        return weight;
    }
}
