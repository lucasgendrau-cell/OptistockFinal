package com.web_app.controller;

import com.web_app.client.OrderClient;
import com.web_app.client.ProductClient;
import com.web_app.client.dto.CreateOrderRequest;
import com.web_app.client.dto.OrderView;
import com.web_app.client.dto.UpdateOrderStatusRequest;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * MANAGER/ADMIN voient et creent toutes les commandes ; un compte
 * FOURNISSEUR (une fois qu'il en existe un cote authentification) ne verrait
 * que les siennes via /api/orders/supplier/{id} - la restriction reelle est
 * de toute facon deja imposee cote order-service (OrderAccessGuard), cette
 * page ne fait que ne pas proposer ce qu'il n'a pas le droit de voir.
 */
@Controller
@RequestMapping("/orders")
public class OrderWebController {

    private final OrderClient orderClient;
    private final ProductClient productClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public OrderWebController(OrderClient orderClient, ProductClient productClient,
                               FeignErrorMessageExtractor errorMessageExtractor) {
        this.orderClient = orderClient;
        this.productClient = productClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(Model model) {
        String role = currentRole();
        List<OrderView> orders;
        if ("FOURNISSEUR".equals(role)) {
            Long supplierId = currentSupplierId();
            orders = supplierId != null ? orderClient.getBySupplier(supplierId) : List.of();
        } else {
            orders = orderClient.getAll();
        }
        model.addAttribute("orders", orders);

        if ("MANAGER".equals(role) || "ADMIN".equals(role)) {
            model.addAttribute("products", productClient.getAll());
        }
        return "orders";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public String create(@RequestParam Long productId,
                          @RequestParam Long supplierId,
                          @RequestParam Integer quantity,
                          @RequestParam(required = false) LocalDate expectedDeliveryDate,
                          RedirectAttributes redirectAttributes) {
        try {
            orderClient.create(new CreateOrderRequest(productId, supplierId, quantity, expectedDeliveryDate));
            redirectAttributes.addFlashAttribute("success", "Commande creee");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                                @RequestParam String status,
                                RedirectAttributes redirectAttributes) {
        try {
            orderClient.updateStatus(id, new UpdateOrderStatusRequest(status));
            redirectAttributes.addFlashAttribute("success", "Statut mis a jour");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    private String currentRole() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse(null);
    }

    private Long currentSupplierId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object details = authentication.getDetails();
        return details instanceof Long ? (Long) details : null;
    }
}
