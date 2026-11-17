package com.audit_service.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_logs")
public class AuditLog {

    @Id
    private String id;

    private Instant timestamp;

    /** Username tel qu'extrait du claim "sub" du JWT de l'appelant. */
    private String username;

    private String role;

    private String action;

    private String entity;

    private String entityId;

    private Map<String, Object> details;

    private boolean success;
}
