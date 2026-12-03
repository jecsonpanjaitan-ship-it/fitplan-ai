package com.fitplan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

/** Rencana latihan satu minggu (mulai Senin) milik satu pengguna. */
@Entity
@Table(name = "workout_plans",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "week_start"}))
public class WorkoutPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    protected WorkoutPlan() {
    }

    public WorkoutPlan(AppUser user, LocalDate weekStart) {
        this.user = user;
        this.weekStart = weekStart;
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
}
