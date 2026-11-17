package com.stock_service.controller;

import com.stock_service.model.Supplier;
import com.stock_service.service.SupplierService;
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
 * CRUD complet des fournisseurs. Lecture : EMPLOYE/MANAGER/ADMIN.
 * Ecriture (POST/PUT/DELETE) : MANAGER/ADMIN uniquement.
 * Rappel : un @PreAuthorize pose sur une methode REMPLACE celui de la classe.
 */
@RestController
@RequestMapping("/api/suppliers")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class SupplierController {

    private final AuditPublisher auditPublisher;

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.supplierService = supplierService;
    }

    @GetMapping
    public ResponseEntity<List<Supplier>> getAll() {
        return ResponseEntity.ok(supplierService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Supplier> getById(@PathVariable Long id) {
        return ResponseEntity.ok(supplierService.getById(id));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<Supplier> create(@Valid @RequestBody Supplier supplier) {
        Supplier created = supplierService.create(supplier);
        auditPublisher.publish("CREATE", "SUPPLIER", created.getId(), java.util.Map.of("name", created.getName()));
        return ResponseEntity.status(201).body(created);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Supplier> update(@PathVariable Long id, @Valid @RequestBody Supplier supplier) {
        Supplier updated = supplierService.update(id, supplier);
        auditPublisher.publish("UPDATE", "SUPPLIER", id, java.util.Map.of("name", updated.getName()));
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        supplierService.delete(id);
        auditPublisher.publish("DELETE", "SUPPLIER", id, null);
        return ResponseEntity.noContent().build();
    }
}
