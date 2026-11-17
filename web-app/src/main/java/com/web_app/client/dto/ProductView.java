package com.web_app.client.dto;

import java.math.BigDecimal;

public record ProductView(
        Long id,
        String reference,
        String name,
        String description,
        BigDecimal price,
        Integer minimumQuantity,
        CategoryView category,
        SupplierView supplier
) {
}
