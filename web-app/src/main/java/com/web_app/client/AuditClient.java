package com.web_app.client;

import com.web_app.client.dto.AuditLogView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/** Journal d'audit (audit-service / MongoDB), lecture reservee a l'ADMIN. */
@FeignClient(name = "GATEWAY", contextId = "auditClient", path = "/api/audit")
public interface AuditClient {

    @GetMapping
    List<AuditLogView> getAll();

    @GetMapping("/user/{username}")
    List<AuditLogView> getByUser(@PathVariable("username") String username);
}
