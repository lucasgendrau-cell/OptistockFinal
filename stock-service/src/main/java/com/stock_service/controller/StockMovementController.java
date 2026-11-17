package com.stock_service.controller;

import com.stock_service.dto.StockAdjustmentRequest;
import com.stock_service.dto.StockEntryRequest;
import com.stock_service.dto.StockExitRequest;
import com.stock_service.dto.StockTransferRequest;
import com.stock_service.model.Movement;
import com.stock_service.model.Stock;
import com.stock_service.service.StockMovementService;
import jakarta.validation.Valid;
import com.stock_service.audit.AuditPublisher;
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

@RestController
@RequestMapping("/api/stocks")
public class StockMovementController {

    private final AuditPublisher auditPublisher;

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService,
            AuditPublisher auditPublisher) {
        this.auditPublisher = auditPublisher;
        this.stockMovementService = stockMovementService;
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @PostMapping("/entries")
    public ResponseEntity<Movement> entry(@Valid @RequestBody StockEntryRequest request,
                                           @AuthenticationPrincipal Jwt jwt) {
        Movement movement = stockMovementService.recordEntry(request, jwt.getSubject());
        auditPublisher.publish("STOCK_ENTRY", "STOCK", request.productId(), java.util.Map.of("quantity", movement.getQuantity()));
        return ResponseEntity.status(201).body(movement);
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @PostMapping("/exits")
    public ResponseEntity<Movement> exit(@Valid @RequestBody StockExitRequest request,
                                          @AuthenticationPrincipal Jwt jwt) {
        Movement movement = stockMovementService.recordExit(request, jwt.getSubject());
        auditPublisher.publish("STOCK_EXIT", "STOCK", request.productId(), java.util.Map.of("quantity", movement.getQuantity()));
        return ResponseEntity.status(201).body(movement);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/transfers")
    public ResponseEntity<Movement> transfer(@Valid @RequestBody StockTransferRequest request,
                                              @AuthenticationPrincipal Jwt jwt) {
        Movement movement = stockMovementService.recordTransfer(request, jwt.getSubject());
        auditPublisher.publish("STOCK_TRANSFER", "STOCK", request.productId(), java.util.Map.of("quantity", movement.getQuantity()));
        return ResponseEntity.status(201).body(movement);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/adjustments")
    public ResponseEntity<Movement> adjust(@Valid @RequestBody StockAdjustmentRequest request,
                                            @AuthenticationPrincipal Jwt jwt) {
        Movement movement = stockMovementService.recordAdjustment(request, jwt.getSubject());
        auditPublisher.publish("STOCK_ADJUSTMENT", "STOCK", request.productId(), java.util.Map.of("quantity", movement.getQuantity()));
        return ResponseEntity.status(201).body(movement);
    }

    /** Etat complet du stock (une ligne par couple produit x emplacement). */
    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @GetMapping
    public ResponseEntity<List<Stock>> getAllStocks() {
        return ResponseEntity.ok(stockMovementService.getAllStocks());
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @GetMapping("/{productId}")
    public ResponseEntity<List<Stock>> getStock(@PathVariable Long productId) {
        return ResponseEntity.ok(stockMovementService.getStockByProduct(productId));
    }
}
