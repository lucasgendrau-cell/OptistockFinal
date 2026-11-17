package com.web_app.controller;

import com.web_app.client.CategoryClient;
import com.web_app.client.LocationClient;
import com.web_app.client.SupplierClient;
import com.web_app.client.dto.CategoryView;
import com.web_app.client.dto.LocationView;
import com.web_app.client.dto.SupplierView;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Categorie/Fournisseur/Emplacement doivent exister avant de pouvoir creer
 * un produit ou faire une entree de stock : cette page est ce qui rend le
 * reste (produits, stock) reellement testable de bout en bout depuis le
 * navigateur plutot qu'uniquement via curl/Postman.
 */
@Controller
@RequestMapping("/referentiels")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class ReferenceDataWebController {

    private final CategoryClient categoryClient;
    private final SupplierClient supplierClient;
    private final LocationClient locationClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public ReferenceDataWebController(CategoryClient categoryClient,
                                       SupplierClient supplierClient,
                                       LocationClient locationClient,
                                       FeignErrorMessageExtractor errorMessageExtractor) {
        this.categoryClient = categoryClient;
        this.supplierClient = supplierClient;
        this.locationClient = locationClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("categories", categoryClient.getAll());
        model.addAttribute("suppliers", supplierClient.getAll());
        model.addAttribute("locations", locationClient.getAll());
        return "referentiels";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/categories")
    public String createCategory(@RequestParam String name, RedirectAttributes redirectAttributes) {
        try {
            categoryClient.create(new CategoryView(null, name));
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/referentiels";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/suppliers")
    public String createSupplier(@RequestParam String name,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) String address,
                                  RedirectAttributes redirectAttributes) {
        try {
            supplierClient.create(new SupplierView(null, name, email, phone, address));
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/referentiels";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/locations")
    public String createLocation(@RequestParam String name,
                                  @RequestParam(required = false) String description,
                                  RedirectAttributes redirectAttributes) {
        try {
            locationClient.create(new LocationView(null, name, description));
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/referentiels";
    }
}
