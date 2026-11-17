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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Referentiels (categories, fournisseurs, emplacements) : CRUD complet.
 * Lecture pour tout le personnel interne, ecriture MANAGER/ADMIN.
 * Chaque action passe par une petite fonction "run" qui traduit une erreur
 * du backend (409 element utilise, 400 champ vide...) en message lisible.
 */
@Controller
@RequestMapping("/referentiels")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class ReferenceDataWebController {

    private static final String REDIRECT = "redirect:/referentiels";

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

    // ---------- Categories ----------

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/categories")
    public String createCategory(@RequestParam String name, RedirectAttributes ra) {
        return run(ra, "Catégorie créée", () -> categoryClient.create(new CategoryView(null, name)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/categories/{id}")
    public String updateCategory(@PathVariable Long id, @RequestParam String name, RedirectAttributes ra) {
        return run(ra, "Catégorie modifiée", () -> categoryClient.update(id, new CategoryView(id, name)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes ra) {
        return run(ra, "Catégorie supprimée", () -> categoryClient.delete(id));
    }

    // ---------- Fournisseurs ----------

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/suppliers")
    public String createSupplier(@RequestParam String name, @RequestParam String email,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String address,
                                 RedirectAttributes ra) {
        return run(ra, "Fournisseur créé", () -> supplierClient.create(new SupplierView(null, name, email, phone, address)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/suppliers/{id}")
    public String updateSupplier(@PathVariable Long id, @RequestParam String name, @RequestParam String email,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String address,
                                 RedirectAttributes ra) {
        return run(ra, "Fournisseur modifié", () -> supplierClient.update(id, new SupplierView(id, name, email, phone, address)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/suppliers/{id}/delete")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes ra) {
        return run(ra, "Fournisseur supprimé", () -> supplierClient.delete(id));
    }

    // ---------- Emplacements ----------

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/locations")
    public String createLocation(@RequestParam String name, @RequestParam(required = false) String description,
                                 RedirectAttributes ra) {
        return run(ra, "Emplacement créé", () -> locationClient.create(new LocationView(null, name, description)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/locations/{id}")
    public String updateLocation(@PathVariable Long id, @RequestParam String name,
                                 @RequestParam(required = false) String description, RedirectAttributes ra) {
        return run(ra, "Emplacement modifié", () -> locationClient.update(id, new LocationView(id, name, description)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/locations/{id}/delete")
    public String deleteLocation(@PathVariable Long id, RedirectAttributes ra) {
        return run(ra, "Emplacement supprimé", () -> locationClient.delete(id));
    }

    // ---------- Edition (un formulaire generique pour les 3 types) ----------

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/{type}/{id}/edit")
    public String editForm(@PathVariable String type, @PathVariable Long id, Model model) {
        switch (type) {
            case "categories" -> model.addAttribute("item", categoryClient.getById(id));
            case "suppliers" -> model.addAttribute("item", supplierClient.getById(id));
            case "locations" -> model.addAttribute("item", locationClient.getById(id));
            default -> {
                return REDIRECT;
            }
        }
        model.addAttribute("type", type);
        return "referentiel-edit";
    }

    private String run(RedirectAttributes ra, String successMessage, Runnable action) {
        try {
            action.run();
            ra.addFlashAttribute("success", successMessage);
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return REDIRECT;
    }
}
