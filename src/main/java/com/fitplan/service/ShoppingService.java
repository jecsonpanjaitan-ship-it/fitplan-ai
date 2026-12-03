package com.fitplan.service;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.ShoppingCategory;
import com.fitplan.domain.ShoppingItem;
import com.fitplan.repo.ShoppingItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ShoppingService {

    /** Ringkasan kemajuan belanja. */
    public record Progress(int total, int checked, int percent) {
        public int remaining() {
            return total - checked;
        }
    }

    private final ShoppingItemRepository items;
    private final MealService mealService;
    private final PlanService planService;

    public ShoppingService(ShoppingItemRepository items, MealService mealService, PlanService planService) {
        this.items = items;
        this.mealService = mealService;
        this.planService = planService;
    }

    public LocalDate weekStart() {
        return PlanService.weekStartOf(planService.today());
    }

    /** Daftar minggu ini. Dibuat otomatis dari rencana makan jika masih kosong. */
    @Transactional
    public List<ShoppingItem> current(AppUser user) {
        List<ShoppingItem> existing = items.findByUserAndWeekStartOrderByIdAsc(user, weekStart());
        if (existing.isEmpty()) {
            regenerate(user);
            existing = items.findByUserAndWeekStartOrderByIdAsc(user, weekStart());
        }
        return existing;
    }

    /** Satu kelompok barang beserta jumlah yang belum dibeli. */
    public record Group(ShoppingCategory category, List<ShoppingItem> items, int remaining) {
        public String label() {
            return category.getLabel();
        }

        public String css() {
            return category.getCss();
        }
    }

    public static List<Group> grouped(List<ShoppingItem> list) {
        List<Group> groups = new ArrayList<>();
        for (ShoppingCategory c : ShoppingCategory.values()) {
            List<ShoppingItem> inCategory = list.stream()
                    .filter(i -> i.getCategory() == c)
                    .sorted(Comparator.comparing(ShoppingItem::getLabel))
                    .toList();
            if (!inCategory.isEmpty()) {
                int remaining = (int) inCategory.stream().filter(i -> !i.isChecked()).count();
                groups.add(new Group(c, inCategory, remaining));
            }
        }
        return groups;
    }

    public static Progress progress(List<ShoppingItem> list) {
        int total = list.size();
        int checked = (int) list.stream().filter(ShoppingItem::isChecked).count();
        return new Progress(total, checked, total == 0 ? 0 : Math.round(checked * 100f / total));
    }

    /** Buat ulang bagian otomatis dari rencana makan. Barang tambahan sendiri dan status centang dipertahankan. */
    @Transactional
    public int regenerate(AppUser user) {
        LocalDate week = weekStart();
        List<ShoppingItem> existing = items.findByUserAndWeekStartOrderByIdAsc(user, week);
        Map<String, Boolean> checkedByLabel = new HashMap<>();
        List<ShoppingItem> generated = new ArrayList<>();
        for (ShoppingItem i : existing) {
            if (!i.isCustom()) {
                checkedByLabel.put(i.getLabel().toLowerCase(Locale.ROOT), i.isChecked());
                generated.add(i);
            }
        }
        items.deleteAllInBatch(generated);

        List<ShoppingItem> fresh = new ArrayList<>();
        for (ShoppingListBuilder.Line line : ShoppingListBuilder.build(mealService.weekRecipes(user))) {
            ShoppingItem item = new ShoppingItem(user, week, line.label(), line.category(), false);
            item.setChecked(checkedByLabel.getOrDefault(line.label().toLowerCase(Locale.ROOT), false));
            fresh.add(item);
        }
        items.saveAll(fresh);
        return fresh.size();
    }

    @Transactional
    public void toggle(AppUser user, Long id) {
        ShoppingItem item = owned(user, id);
        item.setChecked(!item.isChecked());
    }

    @Transactional
    public void add(AppUser user, String label, ShoppingCategory category) {
        String clean = label == null ? "" : label.trim();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Nama barang belum diisi.");
        }
        if (clean.length() > 120) {
            throw new IllegalArgumentException("Nama barang terlalu panjang (maksimal 120 karakter).");
        }
        items.save(new ShoppingItem(user, weekStart(), clean, category == null ? ShoppingCategory.OTHER : category, true));
    }

    /** Hanya barang tambahan sendiri yang bisa dihapus. */
    @Transactional
    public void remove(AppUser user, Long id) {
        ShoppingItem item = owned(user, id);
        if (item.isCustom()) {
            items.delete(item);
        }
    }

    private ShoppingItem owned(AppUser user, Long id) {
        return items.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barang tidak ditemukan."));
    }
}
