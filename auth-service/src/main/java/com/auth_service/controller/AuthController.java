package com.auth_service.controller;

import com.auth_service.dto.LoginRequest;
import com.auth_service.dto.LoginResponse;
import com.auth_service.dto.UserSummary;
import com.auth_service.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Consomme par les autres services (ex. messaging-service, pour
     * connaitre le role d'un destinataire avant d'autoriser une
     * conversation). N'importe quel utilisateur authentifie peut appeler
     * cette route : elle n'expose que username + role, jamais le mot de
     * passe.
     */
    /**
     * Annuaire minimal (username + role des comptes ACTIFS) consomme par
     * messaging-service pour proposer a l'utilisateur la liste des contacts
     * qu'il a le droit de joindre. Route litterale : prioritaire sur
     * /users/{username}.
     */
    @GetMapping("/users/directory")
    public ResponseEntity<java.util.List<UserSummary>> getDirectory() {
        return ResponseEntity.ok(authService.getDirectory());
    }

    @GetMapping("/users/{username}")
    public ResponseEntity<UserSummary> getUser(@PathVariable String username) {
        return ResponseEntity.ok(authService.getUserSummary(username));
    }

    /**
     * Consomme par stock-service pour retrouver le compte FOURNISSEUR a
     * contacter lors d'une demande de reapprovisionnement.
     */
    @GetMapping("/users/by-supplier/{supplierId}")
    public ResponseEntity<UserSummary> getUserBySupplier(@PathVariable Long supplierId) {
        return ResponseEntity.ok(authService.getUserBySupplierId(supplierId));
    }
}
