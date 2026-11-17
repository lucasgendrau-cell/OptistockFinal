package com.messaging_service.dto;

import jakarta.validation.constraints.NotBlank;

public record SendMessageRequest(
        @NotBlank(message = "recipientUsername est obligatoire") String recipientUsername,
        @NotBlank(message = "content est obligatoire") String content
) {
}
