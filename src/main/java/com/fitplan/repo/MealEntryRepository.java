package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.MealEntry;
import com.fitplan.domain.MealPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MealEntryRepository extends JpaRepository<MealEntry, Long> {

    List<MealEntry> findByPlanOrderByDate(MealPlan plan);

    Optional<MealEntry> findByIdAndPlan_User(Long id, AppUser user);

    void deleteByPlan_User(AppUser user);
}
