package com.stock_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Journalisation des actions metier dans audit-service (MongoDB). Le JWT de
 * l'utilisateur est relaye automatiquement par FeignConfig : audit-service
 * en deduit QUI a fait l'action (username + role).
 */
@FeignClient(name = "AUDIT-SERVICE", contextId = "stockAuditClient")
public interface AuditServiceClient {

    @PostMapping("/api/audit")
    void log(@RequestBody Map<String, Object> request);
}
