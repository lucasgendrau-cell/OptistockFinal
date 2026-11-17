package com.web_app.controller;

import com.web_app.client.SupplierClient;
import com.web_app.client.SupplierPortalClient;
import com.web_app.client.dto.RestockRequest;
import com.web_app.security.CurrentUser;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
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
 * Portail fournisseur.
 * <ul>
 *   <li>FOURNISSEUR : /portail affiche SES produits et mouvements (id issu du
 *   JWT). Un acces a /portail/{autreId} est refuse par stock-service (403).</li>
 *   <li>Personnel interne : /portail liste les fournisseurs, /portail/{id}
 *   affiche le portail d'un fournisseur ; MANAGER/ADMIN peuvent lui envoyer
 *   une demande de reapprovisionnement (message dans sa messagerie).</li>
 * </ul>
 */
@Controller
@RequestMapping("/portail")
public class SupplierPortalWebController {

    private final SupplierPortalClient supplierPortalClient;
    private final SupplierClient supplierClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public SupplierPortalWebController(SupplierPortalClient supplierPortalClient,
                                       SupplierClient supplierClient,
                                       FeignErrorMessageExtractor errorMessageExtractor) {
        this.supplierPortalClient = supplierPortalClient;
        this.supplierClient = supplierClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String own(Model model) {
        if (!"FOURNISSEUR".equals(CurrentUser.role())) {
            model.addAttribute("suppliers", supplierClient.getAll());
            model.addAttribute("products", List.of());
            model.addAttribute("movements", List.of());
            return "portail";
        }
        Long supplierId = CurrentUser.supplierId();
        if (supplierId == null) {
            model.addAttribute("error", "Aucun fournisseur n'est associé à ce compte. Contactez un administrateur.");
            model.addAttribute("products", List.of());
            model.addAttribute("movements", List.of());
            return "portail";
        }
        return loadPortal(supplierId, model);
    }

    @GetMapping("/{id}")
    public String forSupplier(@PathVariable Long id, Model model) {
        if (!"FOURNISSEUR".equals(CurrentUser.role())) {
            supplierClient.getAll().stream().filter(s -> s.id().equals(id)).findFirst()
                    .ifPresent(s -> model.addAttribute("supplierName", s.name()));
        }
        return loadPortal(id, model);
    }

    @PostMapping("/{id}/restock-request")
    public String requestRestock(@PathVariable Long id, @RequestParam String message, RedirectAttributes ra) {
        try {
            supplierPortalClient.requestRestock(id, new RestockRequest(message));
            ra.addFlashAttribute("success", "Demande envoyée dans la messagerie du fournisseur");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/portail/" + id;
    }

    private String loadPortal(Long supplierId, Model model) {
        model.addAttribute("supplierId", supplierId);
        try {
            var products = supplierPortalClient.getProducts(supplierId);
            model.addAttribute("products", products);
            if (!model.containsAttribute("supplierName") && !products.isEmpty() && products.get(0).supplier() != null) {
                model.addAttribute("supplierName", products.get(0).supplier().name());
            }
            model.addAttribute("movements", supplierPortalClient.getMovements(supplierId));
        } catch (FeignException ex) {
            model.addAttribute("error", errorMessageExtractor.extract(ex));
            model.addAttribute("products", List.of());
            model.addAttribute("movements", List.of());
        }
        return "portail";
    }
}
