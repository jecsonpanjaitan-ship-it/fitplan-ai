package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.WorkoutEntry;
import com.fitplan.domain.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkoutEntryRepository extends JpaRepository<WorkoutEntry, Long> {

    List<WorkoutEntry> findByPlanOrderByDate(WorkoutPlan plan);

    List<WorkoutEntry> findByPlan_UserAndDateBetweenOrderByDate(AppUser user, LocalDate from, LocalDate to);

    /** Hanya mengembalikan entri jika milik pengguna tersebut. */
    Optional<WorkoutEntry> findByIdAndPlan_User(Long id, AppUser user);

    void deleteByPlan_User(AppUser user);
}
