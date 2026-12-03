package com.fitplan.repo;

import com.fitplan.domain.AppUser;
import com.fitplan.domain.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop50ByUserOrderByIdDesc(AppUser user);

    Optional<ChatMessage> findByIdAndUser(Long id, AppUser user);

    long countByUserAndRoleAndCreatedAtAfter(AppUser user, com.fitplan.domain.ChatRole role, java.time.Instant after);

    void deleteByUser(AppUser user);
}
