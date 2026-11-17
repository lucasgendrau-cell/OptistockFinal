package com.stock_service.controller;

import com.stock_service.audit.AuditPublisher;
import com.stock_service.security.StockSecurityConfig;
import com.stock_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifie que @PreAuthorize est reellement applique par Spring Security (pas
 * juste present dans le code source) : un EMPLOYE peut lire mais pas creer
 * un produit ; un MANAGER peut les deux ; une requete non authentifiee est
 * rejetee. @Import(StockSecurityConfig.class) est necessaire car @WebMvcTest
 * ne charge pas automatiquement les @Configuration "maison" (seulement les
 * controllers et l'auto-configuration Spring Boot).
 */
@WebMvcTest(ProductController.class)
@Import(StockSecurityConfig.class)
class ProductControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private AuditPublisher auditPublisher;

    private static final String PRODUCT_JSON = "{\"reference\":\"VM8-042\",\"name\":\"Vis M8\","
            + "\"price\":12.50,\"minimumQuantity\":50,\"category\":{\"id\":1},\"supplier\":{\"id\":1}}";

    @Test
    @WithMockUser(roles = "EMPLOYE")
    void employe_canListProducts() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "EMPLOYE")
    void employe_cannotCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUCT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void manager_canCreateProduct() throws Exception {
        when(productService.createProduct(any())).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PRODUCT_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void anonymous_isRejected() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }
}
