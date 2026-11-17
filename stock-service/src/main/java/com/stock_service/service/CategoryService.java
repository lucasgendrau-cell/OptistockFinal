package com.stock_service.service;

import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Category;
import com.stock_service.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD du referentiel "Categorie". La suppression d'un element encore reference
 * (par un produit, un stock...) est refusee par PostgreSQL (cle etrangere) :
 * l'exception DataIntegrityViolationException est traduite en 409 par
 * GlobalExceptionHandler, avec un message comprehensible.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie introuvable : " + id));
    }

    @Transactional
    public Category create(Category category) {
        category.setId(null); // l'id est toujours genere par la base, jamais impose par le client
        return categoryRepository.saveAndFlush(category);
    }

    @Transactional
    public Category update(Long id, Category changes) {
        Category existing = getById(id);
        existing.setName(changes.getName());
        return categoryRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        Category existing = getById(id);
        categoryRepository.delete(existing);
        categoryRepository.flush(); // force la verification des cles etrangeres ici (-> 409 propre)
    }
}
