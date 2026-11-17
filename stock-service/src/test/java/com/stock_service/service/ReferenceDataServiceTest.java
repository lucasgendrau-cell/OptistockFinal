package com.stock_service.service;

import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Category;
import com.stock_service.model.Product;
import com.stock_service.model.Supplier;
import com.stock_service.repository.CategoryRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReferenceDataServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @InjectMocks
    private ProductService productService;

    private static Product product(Long categoryId, Long supplierId) {
        Product product = new Product();
        product.setReference("VM8-042");
        product.setName("Vis M8");
        product.setPrice(new BigDecimal("12.50"));
        product.setMinimumQuantity(50);
        product.setCategory(new Category(categoryId, null));
        product.setSupplier(new Supplier(supplierId, null, null, null, null));
        return product;
    }

    @Test
    void create_resolvesCategoryAndSupplier_andIgnoresClientId() {
        Category category = new Category(1L, "Visserie");
        Supplier supplier = new Supplier(2L, "Visto", "v@x.fr", null, null);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(supplierRepository.findById(2L)).thenReturn(Optional.of(supplier));
        when(productRepository.saveAndFlush(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        Product input = product(1L, 2L);
        input.setId(999L); // un client ne doit pas pouvoir imposer un id (ecrasement d'un produit existant)

        Product saved = productService.createProduct(input);

        assertThat(saved.getId()).isNull();
        assertThat(saved.getCategory().getName()).isEqualTo("Visserie");
        assertThat(saved.getSupplier().getName()).isEqualTo("Visto");
    }

    @Test
    void create_rejected_whenCategoryUnknown() {
        when(categoryRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.createProduct(product(5L, 2L)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).saveAndFlush(any());
    }

    @Test
    void create_rejected_whenSupplierMissing() {
        Product input = product(1L, 2L);
        input.setSupplier(null);

        assertThatThrownBy(() -> productService.createProduct(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_unknownProduct_throwsNotFound() {
        when(productRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(42L, product(1L, 2L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void categoryService_update_changesName() {
        CategoryService categoryService = new CategoryService(categoryRepository);
        Category existing = new Category(3L, "Consommables");
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(categoryRepository.saveAndFlush(existing)).thenReturn(existing);

        Category updated = categoryService.update(3L, new Category(null, "Consommables atelier"));

        assertThat(updated.getName()).isEqualTo("Consommables atelier");
    }

    @Test
    void categoryService_delete_unknownId_throwsNotFound() {
        CategoryService categoryService = new CategoryService(categoryRepository);
        when(categoryRepository.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(8L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
