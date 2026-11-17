package com.order_service.dto;

import com.order_service.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull(message = "status est obligatoire") OrderStatus status
) {
}
