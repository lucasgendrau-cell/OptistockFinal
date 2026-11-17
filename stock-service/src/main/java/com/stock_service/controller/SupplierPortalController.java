package com.stock_service.controller;

import com.stock_service.client.AuthServiceClient;
import com.stock_service.client.MessagingServiceClient;
import com.stock_service.client.dto.UserSummary;
import com.stock_service.dto.RestockRequest;
import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Movement;
import com.stock_service.model.Product;
import com.stock_service.repository.MovementRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.security.SupplierAccessGuard;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Portail fournisseur : un compte FOURNISSEUR ne voit ici QUE ses propres
 * produits et mouvements (SupplierAccessGuard, meme principe que
 * OrderAccessGuard dans order-service). La demande de reapprovisionnement
 * reste reservee a MANAGER/ADMIN, comme precise des le depart dans le
 * cahier ("il faut au moins avoir un role manager pour le faire").
 */
@RestController
@RequestMapping("/api/suppliers")
public class SupplierPortalController {

    private final ProductRepository productRepository;
    private final MovementRepository movementRepository;
    private final SupplierAccessGuard accessGuard;
    private final AuthServiceClient authServiceClient;
    private final MessagingServiceClient messagingServiceClient;

    public SupplierPortalController(ProductRepository productRepository,
                                     MovementRepository movementRepository,
                                     SupplierAccessGuard accessGuard,
                                     AuthServiceClient authServiceClient,
                                     MessagingServiceClient messagingServiceClient) {
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
        this.accessGuard = accessGuard;
        this.authServiceClient = authServiceClient;
        this.messagingServiceClient = messagingServiceClient;
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN','FOURNISSEUR')")
    @GetMapping("/{id}/products")
    public ResponseEntity<List<Product>> getProducts(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        if (!accessGuard.canAccessSupplier(id, jwt)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(productRepository.findBySupplierId(id));
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN','FOURNISSEUR')")
    @GetMapping("/{id}/movements")
    public ResponseEntity<List<Movement>> getMovements(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        if (!accessGuard.canAccessSupplier(id, jwt)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(movementRepository.findByProduct_Supplier_IdOrderByMovementDateDesc(id));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/{id}/restock-request")
    public ResponseEntity<Void> requestRestock(@PathVariable Long id, @Valid @RequestBody RestockRequest request) {
        UserSummary supplierAccount;
        try {
            supplierAccount = authServiceClient.getUserBySupplier(id);
        } catch (RuntimeException ex) {
            throw new ResourceNotFoundException("Aucun compte fournisseur associe a l'id " + id);
        }

        messagingServiceClient.send(Map.of(
                "recipientUsername", supplierAccount.username(),
                "content", request.message()
        ));

        return ResponseEntity.accepted().build();
    }
}
