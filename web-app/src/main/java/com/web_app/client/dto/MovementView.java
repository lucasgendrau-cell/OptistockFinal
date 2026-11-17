package com.web_app.client.dto;

import java.time.LocalDateTime;

public record MovementView(
        Long id,
        String type,
        Integer quantity,
        LocalDateTime movementDate,
        String reason,
        ProductView product,
        String username
) {
}
