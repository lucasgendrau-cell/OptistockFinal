package com.web_app.client.dto;

import java.time.LocalDateTime;

public record MessageView(Long id, String content, LocalDateTime sentAt, boolean read, String senderUsername) {
}
