package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

    Optional<WorkoutPlan> findByUserAndWeekStart(AppUser user, LocalDate weekStart);

    void deleteByUser(AppUser user);
}
