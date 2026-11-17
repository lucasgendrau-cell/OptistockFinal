package com.order_service.controller;

import com.order_service.dto.CreateOrderRequest;
import com.order_service.dto.UpdateOrderRequest;
import com.order_service.dto.UpdateOrderStatusRequest;
import com.order_service.model.Order;
import com.order_service.security.OrderAccessGuard;
import com.order_service.service.OrderService;
import jakarta.validation.Valid;
import com.order_service.audit.AuditPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final AuditPublisher auditPublisher;

    private final OrderService orderService;
    private final OrderAccessGuard accessGuard;

    public OrderController(OrderService orderService, OrderAccessGuard accessGuard,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.orderService = orderService;
        this.accessGuard = accessGuard;
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<Order> create(@Valid @RequestBody CreateOrderRequest request) {
        Order created = orderService.create(request);
        auditPublisher.publish("CREATE", "ORDER", created.getId(), java.util.Map.of("productId", created.getProductId(), "quantity", created.getQuantity()));
        return ResponseEntity.status(201).body(created);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping
    public ResponseEntity<List<Order>> getAll() {
        return ResponseEntity.ok(orderService.getAll());
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','FOURNISSEUR')")
    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Order order = orderService.getById(id);
        if (!accessGuard.canAccessSupplier(order.getSupplierId(), jwt)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(order);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','FOURNISSEUR')")
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<Order>> getBySupplier(@PathVariable Long supplierId, @AuthenticationPrincipal Jwt jwt) {
        if (!accessGuard.canAccessSupplier(supplierId, jwt)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(orderService.getBySupplier(supplierId));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN','FOURNISSEUR')")
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id,
                                               @Valid @RequestBody UpdateOrderStatusRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        Order existing = orderService.getById(id);
        if (!accessGuard.canAccessSupplier(existing.getSupplierId(), jwt)) {
            return ResponseEntity.status(403).build();
        }
        Order updated = orderService.updateStatus(id, request.status());
        auditPublisher.publish("STATUS_CHANGE", "ORDER", id, java.util.Map.of("status", updated.getStatus().name()));
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Order> update(@PathVariable Long id, @Valid @RequestBody UpdateOrderRequest request) {
        Order updated = orderService.update(id, request.quantity(), request.expectedDeliveryDate());
        auditPublisher.publish("UPDATE", "ORDER", id, java.util.Map.of("quantity", updated.getQuantity()));
        return ResponseEntity.ok(updated);
    }

    /** Annulation (suppression) : uniquement tant que la commande est COMMANDEE, sinon 409. */
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        auditPublisher.publish("CANCEL", "ORDER", id, null);
        return ResponseEntity.noContent().build();
    }
}
