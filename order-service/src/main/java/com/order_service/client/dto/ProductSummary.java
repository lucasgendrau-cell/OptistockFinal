package com.order_service.client.dto;

/**
 * Vue minimale d'un Product de stock-service, telle qu'exposee par
 * GET /api/products/{id}. On ne recopie que ce dont order-service a besoin,
 * pas l'entite complete.
 */
public record ProductSummary(
        Long id,
        String reference,
        String name
) {
}
