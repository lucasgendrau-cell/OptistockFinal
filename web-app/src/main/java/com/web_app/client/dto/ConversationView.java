package com.web_app.client.dto;

import java.time.LocalDateTime;

public record ConversationView(
        Long id,
        String user1Username,
        String user2Username,
        LocalDateTime createdAt,
        String otherUsername,
        long unreadCount,
        LocalDateTime lastMessageAt
) {
}
