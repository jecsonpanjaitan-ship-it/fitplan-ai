package com.fitplan.service;

/** Ringkasan konsistensi untuk dashboard dan halaman progres. */
public record ProgressSummary(
        int scorePercent,
        ConsistencyCalculator.Level level,
        int countedDays,
        int streak,
        int doneThisWeek,
        int plannedThisWeek,
        int minutesThisWeek) {
}
