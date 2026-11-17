package com.web_app.client.dto;

import java.time.LocalDate;

public record CreateOrderRequest(Long productId, Long supplierId, Integer quantity, LocalDate expectedDeliveryDate) {
}
