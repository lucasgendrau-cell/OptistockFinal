package com.stock_service.service;

import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Location;
import com.stock_service.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD du referentiel "Emplacement". La suppression d'un element encore reference
 * (par un produit, un stock...) est refusee par PostgreSQL (cle etrangere) :
 * l'exception DataIntegrityViolationException est traduite en 409 par
 * GlobalExceptionHandler, avec un message comprehensible.
 */
@Service
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional(readOnly = true)
    public List<Location> getAll() {
        return locationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Location getById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emplacement introuvable : " + id));
    }

    @Transactional
    public Location create(Location location) {
        location.setId(null); // l'id est toujours genere par la base, jamais impose par le client
        return locationRepository.saveAndFlush(location);
    }

    @Transactional
    public Location update(Long id, Location changes) {
        Location existing = getById(id);
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        return locationRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        Location existing = getById(id);
        locationRepository.delete(existing);
        locationRepository.flush(); // force la verification des cles etrangeres ici (-> 409 propre)
    }
}
