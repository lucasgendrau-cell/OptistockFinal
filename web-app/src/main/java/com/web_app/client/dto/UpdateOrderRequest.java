package com.web_app.client.dto;

import java.time.LocalDate;

public record UpdateOrderRequest(Integer quantity, LocalDate expectedDeliveryDate) {
}
