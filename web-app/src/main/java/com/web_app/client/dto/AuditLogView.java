package com.web_app.client.dto;

import java.time.Instant;
import java.util.Map;

public record AuditLogView(
        String id,
        Instant timestamp,
        String username,
        String role,
        String action,
        String entity,
        String entityId,
        Map<String, Object> details,
        boolean success
) {
}
