package com.audit_service.service;

import com.audit_service.dto.CreateAuditLogRequest;
import com.audit_service.model.AuditLog;
import com.audit_service.repository.AuditLogRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog record(CreateAuditLogRequest request, Jwt jwt) {
        AuditLog log = new AuditLog();
        log.setTimestamp(Instant.now());
        log.setUsername(jwt.getSubject());
        log.setRole(jwt.getClaimAsString("role"));
        log.setAction(request.action());
        log.setEntity(request.entity());
        log.setEntityId(request.entityId());
        log.setDetails(request.details());
        log.setSuccess(request.success() == null || request.success());
        return auditLogRepository.save(log);
    }

    public List<AuditLog> getAll() {
        return auditLogRepository.findAll();
    }

    public List<AuditLog> getByUser(String username) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username);
    }

    public List<AuditLog> getByEntity(String entity, String entityId) {
        return auditLogRepository.findByEntityAndEntityIdOrderByTimestampDesc(entity, entityId);
    }
}
