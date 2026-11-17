package com.web_app.controller;

import com.web_app.security.CookieJwtAuthenticationFilter;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Traduction des erreurs du backend en pages lisibles.
 * <p>
 * 401 : le JWT du cookie a expire ou a ete refuse -> on SUPPRIME le cookie
 * et on renvoie au login avec un message explicite (avant, une 401 de
 * n'importe quel service devenait une redirection muette vers /login, ce qui
 * masquait les vrais bugs). Les erreurs sont journalisees pour le debogage.
 */
@ControllerAdvice
public class WebExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(WebExceptionHandler.class);
    private static final String ERROR_VIEW = "error-generic";

    private final FeignErrorMessageExtractor errorMessageExtractor;

    public WebExceptionHandler(FeignErrorMessageExtractor errorMessageExtractor) {
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @ExceptionHandler(FeignException.Unauthorized.class)
    public String handleUnauthorized(FeignException.Unauthorized ex, HttpServletResponse response) {
        LOG.warn("401 recu du backend ({}) : session expiree ou JWT refuse", ex.request() != null ? ex.request().url() : "?");
        Cookie cookie = new Cookie(CookieJwtAuthenticationFilter.COOKIE_NAME, "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return "redirect:/login?expired";
    }

    @ExceptionHandler({FeignException.Forbidden.class, AccessDeniedException.class})
    public String handleForbidden(Exception ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("title", "Accès refusé");
        model.addAttribute("message", "Vous n'avez pas les droits pour accéder à cette page ou à cette donnée.");
        return ERROR_VIEW;
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public String handleNotFound(FeignException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("title", "Élément introuvable");
        model.addAttribute("message", errorMessageExtractor.extract(ex));
        return ERROR_VIEW;
    }

    @ExceptionHandler(FeignException.class)
    public String handleOther(FeignException ex, Model model, HttpServletResponse response) {
        LOG.error("Erreur backend {} sur {}", ex.status(), ex.request() != null ? ex.request().url() : "?", ex);
        response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
        model.addAttribute("title", "Service indisponible");
        model.addAttribute("message", ex.status() == 503 || ex.status() == -1
                ? "Un service d'OptiStock ne répond pas pour le moment. Réessayez dans quelques secondes."
                : errorMessageExtractor.extract(ex));
        return ERROR_VIEW;
    }
}
