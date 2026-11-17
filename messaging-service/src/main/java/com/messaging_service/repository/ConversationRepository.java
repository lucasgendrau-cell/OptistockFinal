package com.messaging_service.repository;

import com.messaging_service.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByUser1UsernameAndUser2Username(String user1Username, String user2Username);

    List<Conversation> findByUser1UsernameOrUser2Username(String user1Username, String user2Username);
}
