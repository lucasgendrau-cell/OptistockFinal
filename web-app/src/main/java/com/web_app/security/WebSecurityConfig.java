package com.web_app.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * CSRF est actif (contrairement a une premiere passe ou il avait ete
 * desactive - corrige ici). Comme l'authentification est stateless (JWT en
 * cookie, pas de HttpSession), le stockage par defaut base sur la session
 * (HttpSessionCsrfTokenRepository) ne convient pas : CookieCsrfTokenRepository
 * est fait pour ce cas exactement.
 * <p>
 * Thymeleaf (integration Spring native, sans dependance supplementaire)
 * injecte automatiquement le champ cache _csrf dans tout formulaire
 * th:action="..." method="post" - aucun template n'a besoin d'etre modifie.
 * <p>
 * CsrfTokenRequestAttributeHandler (plutot que le XorCsrfTokenRequestAttributeHandler
 * par defaut) : evite un probleme connu de "Invalid CSRF token" documente
 * avec CookieCsrfTokenRepository. On perd la protection BREACH additionnelle
 * du handler XOR (hardening supplementaire, pas une faille en soi) - un
 * compromis raisonnable pour ce projet.
 */
@Configuration
@EnableMethodSecurity
public class WebSecurityConfig {

    private final CookieJwtAuthenticationFilter cookieJwtAuthenticationFilter;

    public WebSecurityConfig(CookieJwtAuthenticationFilter cookieJwtAuthenticationFilter) {
        this.cookieJwtAuthenticationFilter = cookieJwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .anonymous(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/favicon.ico", "/actuator/health/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .addFilterBefore(cookieJwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(
                        (request, response, authException) -> response.sendRedirect("/login")))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .deleteCookies(CookieJwtAuthenticationFilter.COOKIE_NAME)
                        .logoutSuccessUrl("/login?logout"));
        return http.build();
    }
}
