package com.auth_service.service;

import com.auth_service.client.AuditServiceClient;
import com.auth_service.dto.LoginRequest;
import com.auth_service.dto.LoginResponse;
import com.auth_service.dto.UserSummary;
import com.auth_service.exception.UserNotFoundException;
import com.auth_service.model.User;
import com.auth_service.repository.UserRepository;
import com.auth_service.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditServiceClient auditServiceClient;

    public AuthService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService,
                        AuditServiceClient auditServiceClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditServiceClient = auditServiceClient;
    }

    public LoginResponse login(LoginRequest request) {
        // Meme message d'erreur que le compte n'existe pas ou que le mot de
        // passe soit faux : ne jamais laisser deviner si un identifiant existe.
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Identifiants invalides");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Identifiants invalides");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getFournisseurRefId());
        recordLoginAudit(user, token);
        return new LoginResponse(token, user.getUsername(), user.getRole().name());
    }

    public java.util.List<UserSummary> getDirectory() {
        return userRepository.findAll().stream()
                .filter(User::isEnabled)
                .map(user -> new UserSummary(user.getUsername(), user.getRole().name()))
                .sorted(java.util.Comparator.comparing(UserSummary::username))
                .toList();
    }

    public UserSummary getUserSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur introuvable : " + username));
        return new UserSummary(user.getUsername(), user.getRole().name());
    }

    /**
     * Utilise par stock-service pour retrouver QUEL compte FOURNISSEUR
     * correspond a un id de fournisseur (sens inverse de fournisseurRefId,
     * qui va normalement de User vers Fournisseur).
     */
    public UserSummary getUserBySupplierId(Long supplierId) {
        User user = userRepository.findByFournisseurRefId(supplierId)
                .orElseThrow(() -> new UserNotFoundException(
                        "Aucun compte FOURNISSEUR associe a l'id fournisseur : " + supplierId));
        return new UserSummary(user.getUsername(), user.getRole().name());
    }

    /**
     * L'audit ne doit jamais faire echouer un login : si audit-service est
     * injoignable, on avale l'erreur ici (dans un systeme plus mature, on
     * passerait par une file d'evenements/retry plutot qu'un appel
     * synchrone best-effort comme celui-ci).
     */
    private void recordLoginAudit(User user, String token) {
        try {
            auditServiceClient.log("Bearer " + token, Map.of(
                    "action", "LOGIN_SUCCESS",
                    "entity", "USER",
                    "entityId", String.valueOf(user.getId()),
                    "success", true
            ));
        } catch (RuntimeException ex) {
            // best-effort : on ne bloque pas le login pour un souci d'audit
        }
    }
}
