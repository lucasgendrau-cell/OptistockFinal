package com.stock_service.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Relaie le header Authorization de la requete entrante vers les appels
 * Feign sortants (auth-service, messaging-service) - meme pattern que dans
 * messaging-service pour le meme besoin (le JWT du MANAGER qui declenche la
 * demande de reapprovisionnement doit etre transmis, sinon ces appels
 * echoueraient avec 401).
 */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor forwardAuthorizationHeader() {
        return template -> {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String authorization = request.getHeader("Authorization");
                if (authorization != null) {
                    template.header("Authorization", authorization);
                }
            }
        };
    }
}
