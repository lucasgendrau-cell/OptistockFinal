package com.web_app.controller;

import com.web_app.client.CategoryClient;
import com.web_app.client.ProductClient;
import com.web_app.client.SupplierClient;
import com.web_app.client.dto.CreateProductRequest;
import com.web_app.client.dto.IdRef;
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

import java.math.BigDecimal;

@Controller
@RequestMapping("/products")
public class ProductWebController {

    private final ProductClient productClient;
    private final CategoryClient categoryClient;
    private final SupplierClient supplierClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public ProductWebController(ProductClient productClient,
                                 CategoryClient categoryClient,
                                 SupplierClient supplierClient,
                                 FeignErrorMessageExtractor errorMessageExtractor) {
        this.productClient = productClient;
        this.categoryClient = categoryClient;
        this.supplierClient = supplierClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productClient.getAll());
        model.addAttribute("categories", categoryClient.getAll());
        model.addAttribute("suppliers", supplierClient.getAll());
        return "products";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public String create(@RequestParam String reference,
                          @RequestParam String name,
                          @RequestParam(required = false) String description,
                          @RequestParam BigDecimal price,
                          @RequestParam Integer minimumQuantity,
                          @RequestParam Long categoryId,
                          @RequestParam Long supplierId,
                          RedirectAttributes redirectAttributes) {
        try {
            productClient.create(new CreateProductRequest(
                    reference, name, description, price, minimumQuantity,
                    new IdRef(categoryId), new IdRef(supplierId)));
            redirectAttributes.addFlashAttribute("success", "Produit " + reference + " cree");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/products";
    }
}
