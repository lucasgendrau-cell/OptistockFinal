package com.messaging_service.client;

import com.messaging_service.client.dto.UserSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
}
