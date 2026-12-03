package com.fitplan.service;

/** Status tampilan sebuah hari di rencana, gabungan jadwal dan check-in. */
public enum EntryStatus {
    DONE("Selesai", "✓"),
    PARTIAL("Sebagian", "½"),
    MISSED("Terlewat", "×"),
    OVERDUE("Belum check-in", "×"),
    TODAY("Hari ini", ""),
    UPCOMING("Terjadwal", ""),
    REST("Istirahat", "–");

    private final String label;
    private final String symbol;

    EntryStatus(String label, String symbol) {
        this.label = label;
        this.symbol = symbol;
    }

    public String getLabel() {
        return label;
    }

    /** Simbol singkat untuk titik status di kalender minggu. */
    public String getSymbol() {
        return symbol;
    }

    /** Nama kelas CSS untuk warna status. */
    public String getCss() {
        return name().toLowerCase();
    }
}
