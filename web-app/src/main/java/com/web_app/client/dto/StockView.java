package com.web_app.client.dto;

/** Une ligne de stock : quantite d'un produit a un emplacement. */
public record StockView(Long id, Integer quantity, ProductView product, LocationView location) {
}
