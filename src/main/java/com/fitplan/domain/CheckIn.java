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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/** Catatan check-in untuk satu hari latihan. Satu entri hanya punya satu check-in. */
@Entity
@Table(name = "check_ins")
public class CheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "entry_id", nullable = false, unique = true)
    private WorkoutEntry entry;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CheckInStatus status;

    private Integer minutes;

    @Enumerated(EnumType.STRING)
    private Feeling feeling;

    @Column(length = 500)
    private String note;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected CheckIn() {
    }

    public CheckIn(WorkoutEntry entry, AppUser user) {
        this.entry = entry;
        this.user = user;
    }

    public void update(CheckInStatus status, Integer minutes, Feeling feeling, String note) {
        this.status = status;
        this.minutes = status == CheckInStatus.MISSED ? null : minutes;
        this.feeling = status == CheckInStatus.MISSED ? null : feeling;
        this.note = note == null || note.isBlank() ? null : note.trim();
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public WorkoutEntry getEntry() {
        return entry;
    }

    public AppUser getUser() {
        return user;
    }

    public CheckInStatus getStatus() {
        return status;
    }

    public Integer getMinutes() {
        return minutes;
    }

    public Feeling getFeeling() {
        return feeling;
    }

    public String getNote() {
        return note;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
