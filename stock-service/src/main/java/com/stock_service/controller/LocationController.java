package com.stock_service.controller;

import com.stock_service.model.Location;
import com.stock_service.service.LocationService;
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
 * CRUD complet des emplacements. Lecture : EMPLOYE/MANAGER/ADMIN.
 * Ecriture (POST/PUT/DELETE) : MANAGER/ADMIN uniquement.
 * Rappel : un @PreAuthorize pose sur une methode REMPLACE celui de la classe.
 */
@RestController
@RequestMapping("/api/locations")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class LocationController {

    private final AuditPublisher auditPublisher;

    private final LocationService locationService;

    public LocationController(LocationService locationService,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.locationService = locationService;
    }

    @GetMapping
    public ResponseEntity<List<Location>> getAll() {
        return ResponseEntity.ok(locationService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Location> getById(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.getById(id));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<Location> create(@Valid @RequestBody Location location) {
        Location created = locationService.create(location);
        auditPublisher.publish("CREATE", "LOCATION", created.getId(), java.util.Map.of("name", created.getName()));
        return ResponseEntity.status(201).body(created);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Location> update(@PathVariable Long id, @Valid @RequestBody Location location) {
        Location updated = locationService.update(id, location);
        auditPublisher.publish("UPDATE", "LOCATION", id, java.util.Map.of("name", updated.getName()));
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        locationService.delete(id);
        auditPublisher.publish("DELETE", "LOCATION", id, null);
        return ResponseEntity.noContent().build();
    }
}
