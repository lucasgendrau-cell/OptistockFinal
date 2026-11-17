package com.web_app.client.dto;

public record StockEntryRequest(Long productId, Long locationId, Integer quantity, String reason) {
}
