package com.web_app.client.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record OrderView(
        Long id,
        String status,
        Integer quantity,
        LocalDateTime orderDate,
        LocalDateTime shippedDate,
        LocalDate expectedDeliveryDate,
        LocalDateTime actualDeliveryDate,
        Long productId,
        Long supplierId
) {
}
