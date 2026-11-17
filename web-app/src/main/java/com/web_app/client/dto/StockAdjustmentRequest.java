package com.web_app.client.dto;

public record StockAdjustmentRequest(Long productId, Long locationId, Integer newQuantity, String reason) {
}
