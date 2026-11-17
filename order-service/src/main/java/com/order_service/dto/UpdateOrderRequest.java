package com.order_service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/** Modification d'une commande encore au statut COMMANDEE (quantite, date prevue). */
public record UpdateOrderRequest(
        @NotNull(message = "quantity est obligatoire")
        @Positive(message = "quantity doit etre positif") Integer quantity,
        @FutureOrPresent(message = "expectedDeliveryDate ne peut pas etre dans le passe")
        LocalDate expectedDeliveryDate
) {
}
