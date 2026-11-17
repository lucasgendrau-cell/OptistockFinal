package com.stock_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Correction d'inventaire : on fixe la quantite REELLE constatee a un
 * emplacement (ex. apres un comptage physique). Genere un mouvement de type
 * ADJUSTMENT pour garder la trace de l'ecart.
 */
public record StockAdjustmentRequest(
        @NotNull(message = "productId est obligatoire") Long productId,
        @NotNull(message = "locationId est obligatoire") Long locationId,
        @NotNull(message = "newQuantity est obligatoire")
        @PositiveOrZero(message = "newQuantity doit etre positif ou nul") Integer newQuantity,
        String reason
) {
}
