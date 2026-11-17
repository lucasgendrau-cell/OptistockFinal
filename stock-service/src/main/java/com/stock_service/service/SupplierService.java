package com.stock_service.service;

import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Supplier;
import com.stock_service.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD du referentiel "Fournisseur". La suppression d'un element encore reference
 * (par un produit, un stock...) est refusee par PostgreSQL (cle etrangere) :
 * l'exception DataIntegrityViolationException est traduite en 409 par
 * GlobalExceptionHandler, avec un message comprehensible.
 */
@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public List<Supplier> getAll() {
        return supplierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Supplier getById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fournisseur introuvable : " + id));
    }

    @Transactional
    public Supplier create(Supplier supplier) {
        supplier.setId(null); // l'id est toujours genere par la base, jamais impose par le client
        return supplierRepository.saveAndFlush(supplier);
    }

    @Transactional
    public Supplier update(Long id, Supplier changes) {
        Supplier existing = getById(id);
        existing.setName(changes.getName());
        existing.setEmail(changes.getEmail());
        existing.setPhone(changes.getPhone());
        existing.setAddress(changes.getAddress());
        return supplierRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        Supplier existing = getById(id);
        supplierRepository.delete(existing);
        supplierRepository.flush(); // force la verification des cles etrangeres ici (-> 409 propre)
    }
}
