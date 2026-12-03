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
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/** Satu menu pada satu waktu makan di satu hari. Resep diacu lewat id di {@code MealLibrary}. */
@Entity
@Table(name = "meal_entries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"plan_id", "date", "meal_type"}))
public class MealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MealPlan plan;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @Column(name = "recipe_id", nullable = false, length = 60)
    private String recipeId;

    protected MealEntry() {
    }

    public MealEntry(MealPlan plan, LocalDate date, MealType mealType, String recipeId) {
        this.plan = plan;
        this.date = date;
        this.mealType = mealType;
        this.recipeId = recipeId;
    }

    public Long getId() {
        return id;
    }

    public MealPlan getPlan() {
        return plan;
    }

    public LocalDate getDate() {
        return date;
    }

    public MealType getMealType() {
        return mealType;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(String recipeId) {
        this.recipeId = recipeId;
    }
}
