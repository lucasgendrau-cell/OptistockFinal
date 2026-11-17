package com.web_app.config;

import com.web_app.security.CurrentUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Expose l'utilisateur connecte a TOUS les templates (sidebar, boutons
 * conditionnes par role). Pas de dialecte thymeleaf-extras-springsecurity :
 * sa compatibilite avec Spring Security 7 n'etait pas garantie.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("currentUsername")
    public String currentUsername() {
        return CurrentUser.username();
    }

    @ModelAttribute("currentRole")
    public String currentRole() {
        return CurrentUser.role();
    }

    @ModelAttribute("currentSupplierId")
    public Long currentSupplierId() {
        return CurrentUser.supplierId();
    }
}
