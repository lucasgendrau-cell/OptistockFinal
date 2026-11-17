package com.order_service.client.dto;

/**
 * Projection minimale d'un produit de stock-service (Jackson ignore les
 * autres champs). supplier permet de deduire le fournisseur de la commande
 * au lieu de le faire saisir a la main.
 */
public record ProductSummary(
        Long id,
        String reference,
        String name,
        SupplierRef supplier
) {
    public ProductSummary(Long id, String reference, String name) {
        this(id, reference, name, null);
    }

    public record SupplierRef(Long id, String name) {
    }
}
