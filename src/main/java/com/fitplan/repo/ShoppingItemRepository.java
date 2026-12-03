package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.ShoppingItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Long> {

    List<ShoppingItem> findByUserAndWeekStartOrderByIdAsc(AppUser user, LocalDate weekStart);

    Optional<ShoppingItem> findByIdAndUser(Long id, AppUser user);

    void deleteByUser(AppUser user);
}
