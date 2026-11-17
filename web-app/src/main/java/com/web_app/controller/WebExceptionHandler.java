package com.web_app.controller;

import feign.FeignException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Filet de securite generique : sans ca, un 403 renvoye par un microservice
 * (ex. FOURNISSEUR qui tombe sur une page reservee aux roles internes,
 * portail fournisseur pas encore construit cote web-app) remonterait comme
 * une page d'erreur Spring brute plutot qu'un message comprehensible.
 */
@ControllerAdvice
public class WebExceptionHandler {

    @ExceptionHandler(FeignException.Forbidden.class)
    public String handleForbidden(Model model) {
        model.addAttribute("message", "Vous n'avez pas les droits pour accéder à cette page.");
        return "error-generic";
    }

    @ExceptionHandler(FeignException.Unauthorized.class)
    public String handleUnauthorized() {
        return "redirect:/login";
    }
}
