package com.fitplan.service;

import com.fitplan.domain.CheckInStatus;
import com.fitplan.service.ConsistencyCalculator.Item;
import com.fitplan.service.ConsistencyCalculator.Level;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsistencyCalculatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 18);

    private static Item item(int daysAgo, CheckInStatus status) {
        return new Item(TODAY.minusDays(daysAgo), status);
    }

    @Test
    void scoreUsesWeights() {
        List<Item> items = List.of(
                item(3, CheckInStatus.DONE),
                item(2, CheckInStatus.PARTIAL),
                item(1, CheckInStatus.MISSED));
        assertEquals(3, ConsistencyCalculator.countable(items, TODAY));
        assertEquals(50, ConsistencyCalculator.scorePercent(items, TODAY));
    }

    @Test
    void pastWithoutCheckInCountsAsMissed() {
        List<Item> items = List.of(item(2, CheckInStatus.DONE), item(1, null));
        assertEquals(50, ConsistencyCalculator.scorePercent(items, TODAY));
    }

    @Test
    void todayWithoutCheckInIsNotCounted() {
        List<Item> items = List.of(item(1, CheckInStatus.DONE), item(0, null));
        assertEquals(1, ConsistencyCalculator.countable(items, TODAY));
        assertEquals(100, ConsistencyCalculator.scorePercent(items, TODAY));
    }

    @Test
    void todayWithCheckInIsCounted() {
        List<Item> items = List.of(item(0, CheckInStatus.DONE));
        assertEquals(1, ConsistencyCalculator.countable(items, TODAY));
    }

    @Test
    void futureDaysAreIgnored() {
        List<Item> items = List.of(item(-1, null), item(-2, CheckInStatus.DONE));
        assertEquals(0, ConsistencyCalculator.countable(items, TODAY));
        assertEquals(0, ConsistencyCalculator.scorePercent(items, TODAY));
        assertEquals(Level.NONE, ConsistencyCalculator.level(0, 0));
    }

    @Test
    void levelBoundaries() {
        assertEquals(Level.CONSISTENT, ConsistencyCalculator.level(80, 5));
        assertEquals(Level.FAIR, ConsistencyCalculator.level(79, 5));
        assertEquals(Level.FAIR, ConsistencyCalculator.level(50, 5));
        assertEquals(Level.LOW, ConsistencyCalculator.level(49, 5));
    }

    @Test
    void streakCountsDoneAndPartial() {
        List<Item> items = List.of(
                item(3, CheckInStatus.DONE),
                item(2, CheckInStatus.PARTIAL),
                item(1, CheckInStatus.DONE));
        assertEquals(3, ConsistencyCalculator.streak(items, TODAY));
    }

    @Test
    void streakBreaksOnMissed() {
        List<Item> items = List.of(
                item(3, CheckInStatus.DONE),
                item(2, CheckInStatus.MISSED),
                item(1, CheckInStatus.DONE));
        assertEquals(1, ConsistencyCalculator.streak(items, TODAY));
    }

    @Test
    void streakBreaksOnPastUnchecked() {
        List<Item> items = List.of(item(2, CheckInStatus.DONE), item(1, null));
        assertEquals(0, ConsistencyCalculator.streak(items, TODAY));
    }

    @Test
    void todayUncheckedDoesNotBreakStreak() {
        List<Item> items = List.of(item(2, CheckInStatus.DONE), item(1, CheckInStatus.DONE), item(0, null));
        assertEquals(2, ConsistencyCalculator.streak(items, TODAY));
    }
}
