package com.stock_service.controller;

import com.stock_service.model.Product;
import com.stock_service.service.ProductService;
import jakarta.validation.Valid;
import com.stock_service.audit.AuditPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD complet des produits. Lecture : EMPLOYE/MANAGER/ADMIN ;
 * ecriture : MANAGER/ADMIN. GET /{id} est aussi appele par order-service
 * (Feign) pour verifier l'existence d'un produit avant une commande.
 */
@RestController
@RequestMapping("/api/products")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class ProductController {

    private final AuditPublisher auditPublisher;

    private final ProductService productService;

    public ProductController(ProductService productService,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<Product> addProduct(@Valid @RequestBody Product product) {
        Product saved = productService.createProduct(product);
        auditPublisher.publish("CREATE", "PRODUCT", saved.getId(), java.util.Map.of("reference", saved.getReference()));
        return ResponseEntity.status(201).body(saved);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        auditPublisher.publish("UPDATE", "PRODUCT", id, java.util.Map.of("reference", updated.getReference()));
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        auditPublisher.publish("DELETE", "PRODUCT", id, null);
        return ResponseEntity.noContent().build();
    }
}
