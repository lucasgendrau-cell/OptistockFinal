package com.web_app.controller;

import com.web_app.client.SupplierClient;
import com.web_app.client.UserAdminClient;
import com.web_app.client.dto.CreateUserRequest;
import com.web_app.client.dto.SupplierView;
import com.web_app.client.dto.UpdateEnabledRequest;
import com.web_app.client.dto.UpdateUserRequest;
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

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Panel d'administration des comptes (ADMIN uniquement, double controle :
 * ici ET dans auth-service). Creation, modification (email, role,
 * fournisseur lie, reinitialisation du mot de passe), activation et
 * suppression. Le fournisseur lie se choisit dans une liste (plus de saisie
 * d'id a l'aveugle).
 */
@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserWebController {

    private static final String REDIRECT = "redirect:/admin/users";

    private final UserAdminClient userAdminClient;
    private final SupplierClient supplierClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public AdminUserWebController(UserAdminClient userAdminClient, SupplierClient supplierClient,
                                  FeignErrorMessageExtractor errorMessageExtractor) {
        this.userAdminClient = userAdminClient;
        this.supplierClient = supplierClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(Model model) {
        List<UserView> users = userAdminClient.getAll().stream()
                .sorted(Comparator.comparing(UserView::username))
                .toList();
        List<SupplierView> suppliers = supplierClient.getAll();
        model.addAttribute("users", users);
        model.addAttribute("suppliers", suppliers);
        model.addAttribute("supplierNames", suppliers.stream()
                .collect(Collectors.toMap(SupplierView::id, SupplierView::name, (a, b) -> a)));
        return "admin-users";
    }

    @PostMapping
    public String create(@RequestParam String username, @RequestParam String email,
                         @RequestParam String password, @RequestParam String role,
                         @RequestParam(required = false) Long fournisseurRefId,
                         RedirectAttributes ra) {
        try {
            userAdminClient.create(new CreateUserRequest(username, email, password, role,
                    "FOURNISSEUR".equals(role) ? fournisseurRefId : null));
            ra.addFlashAttribute("success", "Compte " + username + " créé");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return REDIRECT;
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userAdminClient.getById(id));
        model.addAttribute("suppliers", supplierClient.getAll());
        return "admin-user-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam String email, @RequestParam String role,
                         @RequestParam(required = false) Long fournisseurRefId,
                         @RequestParam(required = false) String password,
                         RedirectAttributes ra) {
        try {
            userAdminClient.update(id, new UpdateUserRequest(email, role,
                    "FOURNISSEUR".equals(role) ? fournisseurRefId : null,
                    password == null || password.isBlank() ? null : password));
            ra.addFlashAttribute("success", "Compte modifié");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
            return "redirect:/admin/users/" + id + "/edit";
        }
        return REDIRECT;
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, @RequestParam boolean enabled, RedirectAttributes ra) {
        try {
            userAdminClient.setEnabled(id, new UpdateEnabledRequest(!enabled));
            ra.addFlashAttribute("success", enabled ? "Compte désactivé" : "Compte activé");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return REDIRECT;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userAdminClient.delete(id);
            ra.addFlashAttribute("success", "Compte supprimé");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return REDIRECT;
    }

}
