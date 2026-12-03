package com.fitplan.web;

import java.time.LocalDate;

/** Teks tanggal berbahasa Indonesia. */
final class DateText {

    private static final String[] MONTHS = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
            "Agustus", "September", "Oktober", "November", "Desember"};

    private DateText() {
    }

    /** "17–23 November" atau "30 November – 6 Desember". */
    static String weekRange(LocalDate start) {
        LocalDate end = start.plusDays(6);
        String endMonth = MONTHS[end.getMonthValue() - 1];
        if (start.getMonth() == end.getMonth()) {
            return start.getDayOfMonth() + "–" + end.getDayOfMonth() + " " + endMonth;
        }
        return start.getDayOfMonth() + " " + MONTHS[start.getMonthValue() - 1] + " – " + end.getDayOfMonth() + " " + endMonth;
    }
}
