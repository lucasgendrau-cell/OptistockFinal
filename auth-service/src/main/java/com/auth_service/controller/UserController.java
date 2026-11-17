package com.auth_service.controller;

import com.auth_service.dto.CreateUserRequest;
import com.auth_service.dto.UpdateEnabledRequest;
import com.auth_service.dto.UpdateUserRequest;
import com.auth_service.dto.UserView;
import com.auth_service.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD des comptes, reserve a l'ADMIN. Les routes /api/auth/users/{username}
 * et /api/auth/users/by-supplier/{id} (AuthController) restent ouvertes a
 * tout utilisateur authentifie : elles n'exposent que username + role.
 * <p>
 * Pas de conflit de mapping avec GET /api/auth/users/{username} : ici
 * GET /{id} n'accepte qu'un nombre ({id:\d+}).
 */
@RestController
@RequestMapping("/api/auth/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserManagementService userManagementService;

    public UserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @PostMapping
    public ResponseEntity<UserView> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userManagementService.createUser(request));
    }

    @GetMapping
    public ResponseEntity<List<UserView>> getAll() {
        return ResponseEntity.ok(userManagementService.getAllUsers());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<UserView> getById(@PathVariable Long id) {
        return ResponseEntity.ok(userManagementService.getUser(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserView> update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userManagementService.updateUser(id, request));
    }

    @PutMapping("/{id}/enabled")
    public ResponseEntity<UserView> setEnabled(@PathVariable Long id,
                                               @Valid @RequestBody UpdateEnabledRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(userManagementService.setEnabled(id, request.enabled(), jwt.getSubject()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        userManagementService.deleteUser(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
