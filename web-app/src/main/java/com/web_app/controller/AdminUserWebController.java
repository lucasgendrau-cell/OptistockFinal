package com.web_app.controller;

import com.web_app.client.UserAdminClient;
import com.web_app.client.dto.CreateUserRequest;
import com.web_app.client.dto.UpdateEnabledRequest;
import com.web_app.client.dto.UserView;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Page d'administration des comptes : seule facon de creer un utilisateur
 * (EMPLOYE/MANAGER/ADMIN/FOURNISSEUR) puisqu'il n'y a volontairement pas
 * d'auto-inscription. Reservee a ADMIN.
 */
@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserWebController {

    private final UserAdminClient userAdminClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public AdminUserWebController(UserAdminClient userAdminClient, FeignErrorMessageExtractor errorMessageExtractor) {
        this.userAdminClient = userAdminClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(Model model) {
        List<UserView> users = userAdminClient.getAll();
        model.addAttribute("users", users);
        return "admin-users";
    }

    @PostMapping
    public String create(@RequestParam String username,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String role,
                          @RequestParam(required = false) Long fournisseurRefId,
                          RedirectAttributes redirectAttributes) {
        try {
            userAdminClient.create(new CreateUserRequest(username, email, password, role, fournisseurRefId));
            redirectAttributes.addFlashAttribute("success", "Compte " + username + " cree");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, @RequestParam boolean enabled,
                          RedirectAttributes redirectAttributes) {
        try {
            userAdminClient.setEnabled(id, new UpdateEnabledRequest(!enabled));
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/admin/users";
    }
}
