package com.fitplan.service;

import com.fitplan.domain.CheckInStatus;
import com.fitplan.domain.Feeling;

import java.time.LocalDate;

/** Data satu hari rencana yang siap ditampilkan di template. */
public record EntryView(
        Long id,
        LocalDate date,
        String dayLabel,
        int dayOfMonth,
        boolean rest,
        String title,
        String level,
        Integer minutes,
        String focus,
        String equipment,
        EntryStatus status,
        boolean canCheckIn,
        CheckInStatus checkedStatus,
        Integer checkedMinutes,
        Feeling feeling,
        String note) {
}
