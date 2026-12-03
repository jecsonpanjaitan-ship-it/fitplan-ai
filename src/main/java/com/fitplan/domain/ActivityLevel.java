package com.fitplan.domain;

public enum ActivityLevel {
    SEDENTARY("Jarang bergerak", "Lebih banyak duduk, jarang olahraga.", "Pemula"),
    LIGHT("Cukup aktif", "Jalan kaki atau olahraga ringan 1–2 kali seminggu.", "Pemula"),
    ACTIVE("Aktif", "Olahraga teratur 3–4 kali seminggu.", "Menengah"),
    VERY_ACTIVE("Sangat aktif", "Olahraga hampir setiap hari.", "Lanjutan");

    private final String label;
    private final String description;
    private final String workoutLevel;

    ActivityLevel(String label, String description, String workoutLevel) {
        this.label = label;
        this.description = description;
        this.workoutLevel = workoutLevel;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    /** Level latihan yang dipakai generator rencana. */
    public String getWorkoutLevel() {
        return workoutLevel;
    }
}
