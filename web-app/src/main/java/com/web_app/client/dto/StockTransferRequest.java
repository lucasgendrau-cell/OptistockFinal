package com.web_app.client.dto;

public record StockTransferRequest(Long productId, Long fromLocationId, Long toLocationId, Integer quantity) {
}
