package com.web_app.controller;

import com.web_app.client.CategoryClient;
import com.web_app.client.ProductClient;
import com.web_app.client.StockOpsClient;
import com.web_app.client.SupplierClient;
import com.web_app.client.dto.CreateProductRequest;
import com.web_app.client.dto.IdRef;
import com.web_app.client.dto.ProductView;
import com.web_app.client.dto.StockView;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Catalogue produits : liste (avec recherche, filtre categorie et stock
 * total), creation, modification, suppression. Ecriture MANAGER/ADMIN.
 */
@Controller
@RequestMapping("/products")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class ProductWebController {

    private final ProductClient productClient;
    private final CategoryClient categoryClient;
    private final SupplierClient supplierClient;
    private final StockOpsClient stockOpsClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public ProductWebController(ProductClient productClient,
                                CategoryClient categoryClient,
                                SupplierClient supplierClient,
                                StockOpsClient stockOpsClient,
                                FeignErrorMessageExtractor errorMessageExtractor) {
        this.productClient = productClient;
        this.categoryClient = categoryClient;
        this.supplierClient = supplierClient;
        this.stockOpsClient = stockOpsClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {
        String search = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<ProductView> products = productClient.getAll().stream()
                .filter(p -> search.isEmpty()
                        || p.reference().toLowerCase(Locale.ROOT).contains(search)
                        || p.name().toLowerCase(Locale.ROOT).contains(search))
                .filter(p -> categoryId == null || (p.category() != null && categoryId.equals(p.category().id())))
                .toList();
        Map<Long, Integer> totals = stockOpsClient.getAll().stream()
                .collect(Collectors.groupingBy(s -> s.product().id(), Collectors.summingInt(StockView::quantity)));

        model.addAttribute("products", products);
        model.addAttribute("stockTotals", totals);
        model.addAttribute("categories", categoryClient.getAll());
        model.addAttribute("suppliers", supplierClient.getAll());
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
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
            productClient.create(new CreateProductRequest(reference, name, description, price, minimumQuantity,
                    new IdRef(categoryId), new IdRef(supplierId)));
            redirectAttributes.addFlashAttribute("success", "Produit " + reference + " créé");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/products";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productClient.getById(id));
        model.addAttribute("categories", categoryClient.getAll());
        model.addAttribute("suppliers", supplierClient.getAll());
        return "product-edit";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String reference,
                         @RequestParam String name,
                         @RequestParam(required = false) String description,
                         @RequestParam BigDecimal price,
                         @RequestParam Integer minimumQuantity,
                         @RequestParam Long categoryId,
                         @RequestParam Long supplierId,
                         RedirectAttributes redirectAttributes) {
        try {
            productClient.update(id, new CreateProductRequest(reference, name, description, price, minimumQuantity,
                    new IdRef(categoryId), new IdRef(supplierId)));
            redirectAttributes.addFlashAttribute("success", "Produit " + reference + " modifié");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
            return "redirect:/products/" + id + "/edit";
        }
        return "redirect:/products";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productClient.delete(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/products";
    }
}
