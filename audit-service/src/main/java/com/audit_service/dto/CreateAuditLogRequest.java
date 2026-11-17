package com.audit_service.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record CreateAuditLogRequest(
        @NotBlank(message = "action est obligatoire") String action,
        String entity,
        String entityId,
        Map<String, Object> details,
        Boolean success
) {
}
