package com.fitplan.service;

import com.fitplan.domain.UserProfile;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;

import java.util.List;

/**
 * Menyusun 7 entri (Senin–Minggu) untuk satu rencana mingguan.
 * Implementasi awal berbasis aturan; nanti bisa diganti implementasi yang memanggil model AI.
 */
public interface PlanGenerator {

    List<WorkoutEntry> generateWeek(WorkoutPlan plan, UserProfile profile);
}
