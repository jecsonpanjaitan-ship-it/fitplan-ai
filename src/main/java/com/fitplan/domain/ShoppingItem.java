package com.fitplan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Satu barang di daftar belanja minggu tertentu. {@code custom} = ditambahkan sendiri oleh pengguna. */
@Entity
@Table(name = "shopping_items")
public class ShoppingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Column(nullable = false, length = 120)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShoppingCategory category;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean checked;

    @Column(nullable = false, columnDefinition = "boolean not null default false")
    private boolean custom;

    protected ShoppingItem() {
    }

    public ShoppingItem(AppUser user, LocalDate weekStart, String label, ShoppingCategory category, boolean custom) {
        this.user = user;
        this.weekStart = weekStart;
        this.label = label;
        this.category = category;
        this.custom = custom;
    }

    public Long getId() {
        return id;
    }

    public AppUser getUser() {
        return user;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public String getLabel() {
        return label;
    }

    public ShoppingCategory getCategory() {
        return category;
    }

    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public boolean isCustom() {
        return custom;
    }
}
