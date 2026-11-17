package com.order_service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CreateOrderRequest(
        @NotNull(message = "productId est obligatoire") Long productId,
        // Optionnel : si absent, le fournisseur est deduit du produit (stock-service).
        Long supplierId,
        @NotNull @Positive(message = "quantity doit etre positif") Integer quantity,
        @FutureOrPresent(message = "expectedDeliveryDate ne peut pas etre dans le passe")
        LocalDate expectedDeliveryDate
) {
}
