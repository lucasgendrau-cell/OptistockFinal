package com.web_app.client.dto;

public record StockExitRequest(Long productId, Long locationId, Integer quantity, String reason) {
}
