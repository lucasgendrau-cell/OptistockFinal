package com.auth_service.dto;

/**
 * Vue minimale exposee aux autres services (ex. messaging-service, pour
 * resoudre le role d'un destinataire avant d'autoriser une conversation).
 * Ne contient jamais le mot de passe.
 */
public record UserSummary(
        String username,
        String role
) {
}
