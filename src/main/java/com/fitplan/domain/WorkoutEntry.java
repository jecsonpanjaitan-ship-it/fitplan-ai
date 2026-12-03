package com.fitplan.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Satu hari dalam rencana: latihan atau hari istirahat. */
@Entity
@Table(name = "workout_entries")
public class WorkoutEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private WorkoutPlan plan;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private boolean rest;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 30)
    private String level;

    private Integer minutes;

    @Column(length = 120)
    private String focus;

    @Column(length = 80)
    private String equipment;

    protected WorkoutEntry() {
    }

    public static WorkoutEntry restDay(WorkoutPlan plan, LocalDate date) {
        WorkoutEntry e = new WorkoutEntry();
        e.plan = plan;
        e.date = date;
        e.rest = true;
        e.title = "Hari istirahat";
        return e;
    }

    public static WorkoutEntry workout(WorkoutPlan plan, LocalDate date, String title, String level,
                                       int minutes, String focus, String equipment) {
        WorkoutEntry e = new WorkoutEntry();
        e.plan = plan;
        e.date = date;
        e.rest = false;
        e.title = title;
        e.level = level;
        e.minutes = minutes;
        e.focus = focus;
        e.equipment = equipment;
        return e;
    }

    public void setMinutes(Integer minutes) {
        this.minutes = minutes;
    }

    public Long getId() {
        return id;
    }

    public WorkoutPlan getPlan() {
        return plan;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isRest() {
        return rest;
    }

    public String getTitle() {
        return title;
    }

    public String getLevel() {
        return level;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public String getFocus() {
        return focus;
    }

    public String getEquipment() {
        return equipment;
    }
}
