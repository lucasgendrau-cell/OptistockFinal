package com.messaging_service.dto;

import java.time.LocalDateTime;

/**
 * Vue d'une conversation pour la liste de gauche de la messagerie :
 * interlocuteur, nombre de messages non lus et date du dernier message.
 */
public record ConversationSummary(
        Long id,
        String user1Username,
        String user2Username,
        LocalDateTime createdAt,
        String otherUsername,
        long unreadCount,
        LocalDateTime lastMessageAt
) {
}
