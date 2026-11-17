package com.gateway.routes;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions.lb;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

/**
 * Routes du point d'entree unique vers les microservices metier.
 * <p>
 * Chaque route resout le nom logique du service via Eureka (schema lb://) :
 * le gateway ne connait jamais un host:port en dur. Le nom passe a lb(...)
 * doit correspondre a spring.application.name du service cible, tel
 * qu'enregistre aupres d'Eureka (en majuscules par convention).
 * <p>
 * Securite en profondeur : le gateway valide deja le JWT (GatewaySecurityConfig,
 * sauf /api/auth/** ouvert pour le login) ET chaque microservice le revalide
 * et applique ses propres regles de role (@PreAuthorize).
 * <p>
 * Tout nouveau controller de stock-service doit etre ajoute ici (oubli
 * historique de /api/locations/** : page Stock/Referentiels en erreur).
 */
@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouterFunction<ServerResponse> authServiceRoutes() {
        return route("auth-service")
                .route(path("/api/auth/**"), http())
                .filter(lb("AUTH-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> stockServiceRoutes() {
        return route("stock-service")
                .route(
                        path("/api/products/**")
                                .or(path("/api/categories/**"))
                                .or(path("/api/suppliers/**"))
                                .or(path("/api/locations/**"))
                                .or(path("/api/stocks/**"))
                                .or(path("/api/movements/**")),
                        http())
                .filter(lb("STOCK-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoutes() {
        return route("order-service")
                .route(path("/api/orders/**"), http())
                .filter(lb("ORDER-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> messagingServiceRoutes() {
        return route("messaging-service")
                .route(path("/api/messages/**"), http())
                .filter(lb("MESSAGING-SERVICE"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> auditServiceRoutes() {
        return route("audit-service")
                .route(path("/api/audit/**"), http())
                .filter(lb("AUDIT-SERVICE"))
                .build();
    }
}
