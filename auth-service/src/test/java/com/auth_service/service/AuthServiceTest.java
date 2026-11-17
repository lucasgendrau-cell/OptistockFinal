package com.auth_service.service;

import com.auth_service.client.AuditServiceClient;
import com.auth_service.dto.LoginRequest;
import com.auth_service.dto.LoginResponse;
import com.auth_service.model.Role;
import com.auth_service.model.User;
import com.auth_service.repository.UserRepository;
import com.auth_service.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuditServiceClient auditServiceClient;

    @InjectMocks
    private AuthService authService;

    private User buildUser(boolean enabled) {
        User user = new User();
        user.setId(1L);
        user.setUsername("j.dupont");
        user.setEmail("j.dupont@optistock.local");
        user.setPassword("HASHED");
        user.setEnabled(enabled);
        user.setRole(Role.MANAGER);
        return user;
    }

    @Test
    void login_succeeds_withCorrectCredentials() {
        User user = buildUser(true);
        when(userRepository.findByUsername("j.dupont")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "HASHED")).thenReturn(true);
        when(jwtService.generateToken("j.dupont", Role.MANAGER, null)).thenReturn("jwt-token");

        LoginResponse response = authService.login(new LoginRequest("j.dupont", "secret"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("j.dupont");
        assertThat(response.role()).isEqualTo("MANAGER");
    }

    @Test
    void login_rejected_whenUsernameUnknown() {
        when(userRepository.findByUsername("inconnu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("inconnu", "peu importe")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Identifiants invalides");
    }

    @Test
    void login_rejected_whenPasswordWrong() {
        User user = buildUser(true);
        when(userRepository.findByUsername("j.dupont")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("mauvais", "HASHED")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("j.dupont", "mauvais")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Identifiants invalides");
    }

    @Test
    void login_rejected_whenAccountDisabled() {
        User user = buildUser(false);
        when(userRepository.findByUsername("j.dupont")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("j.dupont", "peu importe")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Identifiants invalides");
    }

    @Test
    void login_stillSucceeds_whenAuditServiceUnreachable() {
        // L'audit est best-effort : un souci reseau vers audit-service ne
        // doit jamais empecher un login de reussir.
        User user = buildUser(true);
        when(userRepository.findByUsername("j.dupont")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "HASHED")).thenReturn(true);
        when(jwtService.generateToken("j.dupont", Role.MANAGER, null)).thenReturn("jwt-token");
        doThrow(new RuntimeException("audit-service indisponible"))
                .when(auditServiceClient).log(anyString(), any());

        LoginResponse response = authService.login(new LoginRequest("j.dupont", "secret"));

        assertThat(response.token()).isEqualTo("jwt-token");
    }
}
