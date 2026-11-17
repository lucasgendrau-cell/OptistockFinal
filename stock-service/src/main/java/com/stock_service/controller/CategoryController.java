package com.stock_service.controller;

import com.stock_service.model.Category;
import com.stock_service.service.CategoryService;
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
 * CRUD complet des categories. Lecture : EMPLOYE/MANAGER/ADMIN.
 * Ecriture (POST/PUT/DELETE) : MANAGER/ADMIN uniquement.
 * Rappel : un @PreAuthorize pose sur une methode REMPLACE celui de la classe.
 */
@RestController
@RequestMapping("/api/categories")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class CategoryController {

    private final AuditPublisher auditPublisher;

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAll() {
        return ResponseEntity.ok(categoryService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getById(id));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<Category> create(@Valid @RequestBody Category category) {
        Category created = categoryService.create(category);
        auditPublisher.publish("CREATE", "CATEGORY", created.getId(), java.util.Map.of("name", created.getName()));
        return ResponseEntity.status(201).body(created);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @Valid @RequestBody Category category) {
        Category updated = categoryService.update(id, category);
        auditPublisher.publish("UPDATE", "CATEGORY", id, java.util.Map.of("name", updated.getName()));
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        auditPublisher.publish("DELETE", "CATEGORY", id, null);
        return ResponseEntity.noContent().build();
    }
}
