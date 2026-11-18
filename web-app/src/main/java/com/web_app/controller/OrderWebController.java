package com.web_app.controller;

import com.web_app.client.OrderClient;
import com.web_app.client.ProductClient;
import com.web_app.client.SupplierClient;
import com.web_app.client.SupplierPortalClient;
import com.web_app.client.dto.CreateOrderRequest;
import com.web_app.client.dto.OrderView;
import com.web_app.client.dto.ProductView;
import com.web_app.client.dto.SupplierView;
import com.web_app.client.dto.UpdateOrderRequest;
import com.web_app.client.dto.UpdateOrderStatusRequest;
import com.web_app.security.CurrentUser;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Commandes fournisseurs.
 * <ul>
 *   <li>MANAGER/ADMIN : toutes les commandes, creation, modification et
 *   annulation (tant que COMMANDEE), avancement du statut ;</li>
 *   <li>FOURNISSEUR : uniquement ses commandes (id issu du JWT, jamais d'un
 *   parametre), avancement du statut (expedition, livraison).</li>
 * </ul>
 * Le fournisseur n'est plus saisi a la main : order-service le deduit du produit.
 */
@Controller
@RequestMapping("/orders")
@PreAuthorize("hasAnyRole('MANAGER','ADMIN','FOURNISSEUR')")
public class OrderWebController {

    private final OrderClient orderClient;
    private final ProductClient productClient;
    private final SupplierClient supplierClient;
    private final SupplierPortalClient supplierPortalClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public OrderWebController(OrderClient orderClient, ProductClient productClient,
                              SupplierClient supplierClient, SupplierPortalClient supplierPortalClient,
                              FeignErrorMessageExtractor errorMessageExtractor) {
        this.orderClient = orderClient;
        this.productClient = productClient;
        this.supplierClient = supplierClient;
        this.supplierPortalClient = supplierPortalClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        List<OrderView> orders;
        Map<Long, String> productLabels;
        Map<Long, String> supplierNames;
        if ("FOURNISSEUR".equals(CurrentUser.role())) {
            Long supplierId = CurrentUser.supplierId();
            orders = supplierId != null ? orderClient.getBySupplier(supplierId) : List.of();
            // Un fournisseur n'a pas acces au catalogue complet : on passe par son portail.
            productLabels = supplierId != null ? labels(supplierPortalClient.getProducts(supplierId)) : Map.of();
            supplierNames = Map.of();
        } else {
            orders = orderClient.getAll();
            List<ProductView> products = productClient.getAll();
            productLabels = labels(products);
            supplierNames = supplierClient.getAll().stream()
                    .collect(Collectors.toMap(SupplierView::id, SupplierView::name, (a, b) -> a));
            model.addAttribute("products", products);
        }
        if (status != null && !status.isBlank()) {
            orders = orders.stream().filter(o -> status.equals(o.status())).toList();
        }
        model.addAttribute("orders", orders);
        model.addAttribute("productLabels", productLabels);
        model.addAttribute("supplierNames", supplierNames);
        model.addAttribute("status", status);
        model.addAttribute("today", LocalDate.now());
        return "orders";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public String create(@RequestParam Long productId,
                         @RequestParam Integer quantity,
                         @RequestParam(required = false) LocalDate expectedDeliveryDate,
                         RedirectAttributes ra) {
        try {
            OrderView created = orderClient.create(new CreateOrderRequest(productId, null, quantity, expectedDeliveryDate));
            ra.addFlashAttribute("success", "Commande n°" + created.id() + " créée");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        OrderView order = orderClient.getById(id);
        model.addAttribute("order", order);
        model.addAttribute("productLabel", labels(productClient.getAll()).getOrDefault(order.productId(), "#" + order.productId()));
        return "order-edit";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam Integer quantity,
                         @RequestParam(required = false) LocalDate expectedDeliveryDate,
                         RedirectAttributes ra) {
        try {
            orderClient.update(id, new UpdateOrderRequest(quantity, expectedDeliveryDate));
            ra.addFlashAttribute("success", "Commande n°" + id + " modifiée");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        try {
            orderClient.cancel(id);
            ra.addFlashAttribute("success", "Commande n°" + id + " annulée");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes ra) {
        try {
            orderClient.updateStatus(id, new UpdateOrderStatusRequest(status));
            ra.addFlashAttribute("success", "Statut de la commande n°" + id + " mis à jour");
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/orders";
    }

    private static Map<Long, String> labels(List<ProductView> products) {
        return products.stream().collect(Collectors.toMap(ProductView::id,
                p -> p.reference() + " - " + p.name(), (a, b) -> a, java.util.LinkedHashMap::new));
    }

}
