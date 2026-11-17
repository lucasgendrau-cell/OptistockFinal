package com.audit_service.controller;

import com.audit_service.dto.CreateAuditLogRequest;
import com.audit_service.model.AuditLog;
import com.audit_service.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostMapping
    public ResponseEntity<AuditLog> log(@Valid @RequestBody CreateAuditLogRequest request,
                                         @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(201).body(auditService.record(request, jwt));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<AuditLog>> getAll() {
        return ResponseEntity.ok(auditService.getAll());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditLog>> getByUser(@PathVariable String username) {
        return ResponseEntity.ok(auditService.getByUser(username));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/entity/{entity}/{entityId}")
    public ResponseEntity<List<AuditLog>> getByEntity(@PathVariable String entity, @PathVariable String entityId) {
        return ResponseEntity.ok(auditService.getByEntity(entity, entityId));
    }
}
