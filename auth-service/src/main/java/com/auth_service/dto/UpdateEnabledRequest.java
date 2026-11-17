package com.auth_service.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateEnabledRequest(
        @NotNull(message = "Le champ enabled est obligatoire")
        Boolean enabled
) {
}
