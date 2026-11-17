package com.messaging_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * user1Username/user2Username (pas d'id numerique) : le JWT ne porte que le
 * username (cf. meme choix dans stock-service pour Movement). Les deux
 * usernames sont toujours stockes tries alphabetiquement (voir
 * MessagingService.findOrCreateConversation) pour qu'une conversation
 * A<->B soit unique quel que soit qui a ecrit le premier message.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user1_username", "user2_username"}))
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user1_username", nullable = false)
    private String user1Username;

    @Column(name = "user2_username", nullable = false)
    private String user2Username;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
