package com.stock_service.dto;

import jakarta.validation.constraints.NotBlank;

public record RestockRequest(
        @NotBlank(message = "message est obligatoire") String message
) {
}
