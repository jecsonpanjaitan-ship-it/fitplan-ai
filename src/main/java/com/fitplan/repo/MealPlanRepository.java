package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface MealPlanRepository extends JpaRepository<MealPlan, Long> {

    Optional<MealPlan> findByUserAndWeekStart(AppUser user, LocalDate weekStart);

    void deleteByUser(AppUser user);
}
