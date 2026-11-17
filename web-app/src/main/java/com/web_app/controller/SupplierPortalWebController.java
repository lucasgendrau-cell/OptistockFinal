package com.web_app.controller;

import com.web_app.client.SupplierPortalClient;
import com.web_app.client.dto.RestockRequest;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * /portail (sans id) : un compte FOURNISSEUR y voit SES propres produits et
 * mouvements, resolus depuis le claim supplierId de son propre JWT - jamais
 * un id qu'il aurait pu fournir lui-meme.
 * /portail/{id} : vue MANAGER/ADMIN d'un fournisseur precis, avec la
 * possibilite de lui envoyer une demande de reapprovisionnement.
 */
@Controller
@RequestMapping("/portail")
public class SupplierPortalWebController {

    private final SupplierPortalClient supplierPortalClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public SupplierPortalWebController(SupplierPortalClient supplierPortalClient,
                                        FeignErrorMessageExtractor errorMessageExtractor) {
        this.supplierPortalClient = supplierPortalClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String own(Model model) {
        Long supplierId = currentSupplierId();
        if (supplierId == null) {
            model.addAttribute("error", "Aucun fournisseur associe a ce compte.");
            model.addAttribute("products", java.util.List.of());
            model.addAttribute("movements", java.util.List.of());
            model.addAttribute("supplierId", null);
            return "portail";
        }
        return loadPortal(supplierId, model);
    }

    @GetMapping("/{id}")
    public String forSupplier(@PathVariable Long id, Model model) {
        return loadPortal(id, model);
    }

    @PostMapping("/{id}/restock-request")
    public String requestRestock(@PathVariable Long id, @RequestParam String message,
                                  RedirectAttributes redirectAttributes) {
        try {
            supplierPortalClient.requestRestock(id, new RestockRequest(message));
            redirectAttributes.addFlashAttribute("success", "Demande envoyee au fournisseur");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/portail/" + id;
    }

    private String loadPortal(Long supplierId, Model model) {
        model.addAttribute("supplierId", supplierId);
        try {
            model.addAttribute("products", supplierPortalClient.getProducts(supplierId));
            model.addAttribute("movements", supplierPortalClient.getMovements(supplierId));
        } catch (FeignException ex) {
            model.addAttribute("error", errorMessageExtractor.extract(ex));
            model.addAttribute("products", java.util.List.of());
            model.addAttribute("movements", java.util.List.of());
        }
        return "portail";
    }

    private Long currentSupplierId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        Object details = authentication.getDetails();
        return details instanceof Long ? (Long) details : null;
    }
}
