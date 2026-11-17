package com.auth_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

/**
 * Au moment du login, il n'existe pas encore de header Authorization
 * entrant a relayer (c'est justement ce qu'on est en train de creer) :
 * on passe donc explicitement le token fraichement genere en parametre,
 * plutot que de compter sur un intercepteur global qui n'aurait rien a
 * relayer ici.
 */
@FeignClient(name = "AUDIT-SERVICE")
public interface AuditServiceClient {

    @PostMapping("/api/audit")
    void log(@RequestHeader("Authorization") String authorization, @RequestBody Map<String, Object> request);
}
