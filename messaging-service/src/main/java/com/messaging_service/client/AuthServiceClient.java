package com.messaging_service.client;

import com.messaging_service.client.dto.UserSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * Utilise pour connaitre le role du DESTINATAIRE d'un message (le role de
 * l'expediteur, lui, est deja dans son propre JWT - inutile de le
 * redemander). Le JWT entrant est relaye automatiquement vers cet appel par
 * FeignConfig.forwardAuthorizationHeader().
 */
@FeignClient(name = "AUTH-SERVICE")
public interface AuthServiceClient {

    @GetMapping("/api/auth/users/{username}")
    UserSummary getUser(@PathVariable("username") String username);

    /** Annuaire des comptes actifs (username + role), pour proposer les contacts autorises. */
    @GetMapping("/api/auth/users/directory")
    List<UserSummary> getDirectory();
}
