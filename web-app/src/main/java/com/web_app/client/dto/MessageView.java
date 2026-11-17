package com.web_app.client.dto;

import java.time.LocalDateTime;

public record MessageView(Long id, String content, LocalDateTime sentAt, boolean read, String senderUsername,
                          ConversationRef conversation) {

    /** Seul l'id de la conversation nous interesse (redirection apres envoi). */
    public record ConversationRef(Long id) {
    }
}
