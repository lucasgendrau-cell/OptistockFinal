package com.web_app.client.dto;

import java.math.BigDecimal;

public record CreateProductRequest(
        String reference,
        String name,
        String description,
        BigDecimal price,
        Integer minimumQuantity,
        IdRef category,
        IdRef supplier
) {
}
