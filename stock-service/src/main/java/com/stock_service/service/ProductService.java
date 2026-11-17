package com.stock_service.service;

import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Product;
import com.stock_service.repository.CategoryRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CRUD des produits. La categorie et le fournisseur sont recus sous forme
 * {"id": ...} : on les recharge depuis la base pour (1) verifier qu'ils
 * existent (404 sinon, au lieu d'une erreur SQL) et (2) renvoyer un produit
 * complet (nom de categorie, fournisseur) dans la reponse.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional
    public Product createProduct(Product product) {
        product.setId(null);
        resolveReferences(product, product);
        return productRepository.saveAndFlush(product);
    }

    @Transactional
    public Product updateProduct(Long id, Product changes) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
        existing.setReference(changes.getReference());
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        existing.setPrice(changes.getPrice());
        existing.setMinimumQuantity(changes.getMinimumQuantity());
        resolveReferences(changes, existing);
        return productRepository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
        productRepository.delete(existing);
        productRepository.flush();
    }

    private void resolveReferences(Product source, Product target) {
        if (source.getCategory() == null || source.getCategory().getId() == null) {
            throw new IllegalArgumentException("La categorie est obligatoire");
        }
        if (source.getSupplier() == null || source.getSupplier().getId() == null) {
            throw new IllegalArgumentException("Le fournisseur est obligatoire");
        }
        Long categoryId = source.getCategory().getId();
        Long supplierId = source.getSupplier().getId();
        target.setCategory(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categorie introuvable : " + categoryId)));
        target.setSupplier(supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Fournisseur introuvable : " + supplierId)));
    }
}
