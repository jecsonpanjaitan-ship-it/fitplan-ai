package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.CheckIn;
import com.fitplan.domain.WorkoutEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    Optional<CheckIn> findByEntry(WorkoutEntry entry);

    List<CheckIn> findByUserAndEntry_DateBetween(AppUser user, LocalDate from, LocalDate to);

    List<CheckIn> findTop10ByUserOrderByEntry_DateDesc(AppUser user);

    void deleteByUser(AppUser user);

    Optional<CheckIn> findFirstByUserOrderByUpdatedAtDesc(AppUser user);
}
