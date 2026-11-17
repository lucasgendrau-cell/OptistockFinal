package com.web_app.controller;

import com.web_app.client.AuthClient;
import com.web_app.client.dto.LoginRequest;
import com.web_app.client.dto.LoginResponse;
import com.web_app.security.CookieJwtAuthenticationFilter;
import feign.FeignException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthWebController {

    private final AuthClient authClient;

    public AuthWebController(AuthClient authClient) {
        this.authClient = authClient;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String expired,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (expired != null) {
            model.addAttribute("info", "Votre session a expiré, merci de vous reconnecter.");
        } else if (logout != null) {
            model.addAttribute("info", "Vous êtes déconnecté.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                         @RequestParam String password,
                         HttpServletResponse response,
                         Model model) {
        try {
            LoginResponse loginResponse = authClient.login(new LoginRequest(username, password));

            Cookie cookie = new Cookie(CookieJwtAuthenticationFilter.COOKIE_NAME, loginResponse.token());
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60); // aligne sur optistock.jwt.expiration-minutes (60) d'auth-service
            // cookie.setSecure(true); // a activer des que l'appli tourne en HTTPS
            response.addCookie(cookie);

            if ("FOURNISSEUR".equals(loginResponse.role())) {
                return "redirect:/portail";
            }
            return "redirect:/dashboard";
        } catch (FeignException.Unauthorized ex) {
            model.addAttribute("error", "Identifiant ou mot de passe incorrect");
            return "login";
        } catch (FeignException ex) {
            model.addAttribute("error", "Service d'authentification indisponible pour le moment");
            return "login";
        }
    }
}
