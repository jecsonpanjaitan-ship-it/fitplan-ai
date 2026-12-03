package com.fitplan.service;

import com.fitplan.domain.CheckInStatus;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Logika murni (tanpa Spring/DB) untuk skor konsistensi dan streak.
 *
 * <p>Aturan:
 * <ul>
 *   <li>Hanya hari latihan (bukan istirahat) yang dihitung.</li>
 *   <li>Selesai penuh = 1, sebagian = 0,5, terlewat = 0.</li>
 *   <li>Hari latihan yang sudah lewat tanpa check-in dihitung terlewat.</li>
 *   <li>Hari ini yang belum di-check-in belum dihitung (masih ada waktu), dan tidak memutus streak.</li>
 *   <li>Hari yang belum tiba tidak dihitung.</li>
 * </ul>
 */
public final class ConsistencyCalculator {

    public static final int CONSISTENT_MIN = 80;
    public static final int FAIR_MIN = 50;

    private ConsistencyCalculator() {
    }

    /** Satu hari latihan terjadwal. {@code status} null berarti belum di-check-in. */
    public record Item(LocalDate date, CheckInStatus status) {
    }

    public enum Level {
        NONE("Belum ada data"),
        CONSISTENT("Konsisten"),
        FAIR("Cukup konsisten"),
        LOW("Perlu ditingkatkan");

        private final String label;

        Level(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** Jumlah hari latihan yang ikut dihitung pada skor. */
    public static int countable(List<Item> items, LocalDate today) {
        int n = 0;
        for (Item item : items) {
            if (isCounted(item, today)) {
                n++;
            }
        }
        return n;
    }

    /** Skor 0–100. Mengembalikan 0 jika belum ada hari yang bisa dihitung. */
    public static int scorePercent(List<Item> items, LocalDate today) {
        int counted = 0;
        double points = 0;
        for (Item item : items) {
            if (!isCounted(item, today)) {
                continue;
            }
            counted++;
            if (item.status() != null) {
                points += item.status().getWeight();
            }
        }
        if (counted == 0) {
            return 0;
        }
        return (int) Math.round(points * 100.0 / counted);
    }

    public static Level level(int percent, int countedDays) {
        if (countedDays == 0) {
            return Level.NONE;
        }
        if (percent >= CONSISTENT_MIN) {
            return Level.CONSISTENT;
        }
        if (percent >= FAIR_MIN) {
            return Level.FAIR;
        }
        return Level.LOW;
    }

    /** Jumlah hari latihan berturut-turut (penuh atau sebagian) sampai hari ini. */
    public static int streak(List<Item> items, LocalDate today) {
        List<Item> sorted = items.stream()
                .filter(i -> !i.date().isAfter(today))
                .sorted(Comparator.comparing(Item::date).reversed())
                .toList();
        int streak = 0;
        for (Item item : sorted) {
            if (item.status() == null) {
                if (item.date().equals(today)) {
                    continue;
                }
                break;
            }
            if (item.status() == CheckInStatus.MISSED) {
                break;
            }
            streak++;
        }
        return streak;
    }

    private static boolean isCounted(Item item, LocalDate today) {
        if (item.date().isAfter(today)) {
            return false;
        }
        return item.status() != null || item.date().isBefore(today);
    }
}
