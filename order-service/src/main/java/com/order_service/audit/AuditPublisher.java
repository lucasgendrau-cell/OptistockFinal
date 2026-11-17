package com.order_service.audit;

import com.order_service.client.AuditServiceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Envoi "best-effort" d'un evenement d'audit : si audit-service est
 * indisponible, l'action metier n'est PAS annulee (on journalise un warning).
 * Choix assume : la disponibilite du metier prime sur l'exhaustivite de
 * l'audit. Evolution possible : file de messages (RabbitMQ/Kafka) pour ne
 * perdre aucun evenement.
 */
@Component
public class AuditPublisher {

    private static final Logger LOG = LoggerFactory.getLogger(AuditPublisher.class);

    private final AuditServiceClient auditServiceClient;

    public AuditPublisher(AuditServiceClient auditServiceClient) {
        this.auditServiceClient = auditServiceClient;
    }

    public void publish(String action, String entity, Object entityId, Map<String, Object> details) {
        Map<String, Object> event = new HashMap<>();
        event.put("action", action);
        event.put("entity", entity);
        event.put("entityId", entityId == null ? null : String.valueOf(entityId));
        event.put("details", details == null ? Map.of() : details);
        event.put("success", true);
        try {
            auditServiceClient.log(event);
        } catch (RuntimeException ex) {
            LOG.warn("Audit non enregistre ({} {} {}) : {}", action, entity, entityId, ex.getMessage());
        }
    }
}
