package com.stock_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockTransferRequest(
        @NotNull(message = "productId est obligatoire") Long productId,
        @NotNull(message = "fromLocationId est obligatoire") Long fromLocationId,
        @NotNull(message = "toLocationId est obligatoire") Long toLocationId,
        @NotNull @Positive(message = "quantity doit etre positif") Integer quantity
) {
}
