package com.messaging_service.repository;

import com.messaging_service.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderBySentAtAsc(Long conversationId);

    long countByConversationIdAndReadFalseAndSenderUsernameNot(Long conversationId, String username);

    Optional<Message> findFirstByConversationIdOrderBySentAtDesc(Long conversationId);
}
