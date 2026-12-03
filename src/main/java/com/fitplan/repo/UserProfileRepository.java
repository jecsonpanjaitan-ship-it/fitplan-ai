package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUser(AppUser user);

    void deleteByUser(AppUser user);
}
