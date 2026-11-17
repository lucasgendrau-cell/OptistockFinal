package com.auth_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * auth-service n'expose (pour l'instant) que POST /api/auth/login en public.
 * Tout le reste est ferme par defaut (anyRequest().authenticated()), meme si
 * rien d'autre n'est encore expose : ca evite d'ouvrir accidentellement un
 * futur endpoint (ex. gestion des utilisateurs) sans y avoir reflechi.
 * <p>
 * Pas d'AuthenticationManager ici : pour un login JWT stateless, comparer le
 * mot de passe directement dans AuthService (via PasswordEncoder) est plus
 * simple a expliquer et suffisant tant qu'il n'y a qu'un seul mode
 * d'authentification.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated());
        return http.build();
    }
}
