package com.stock_service.controller;

import com.stock_service.dto.StockEntryRequest;
import com.stock_service.dto.StockExitRequest;
import com.stock_service.dto.StockTransferRequest;
import com.stock_service.model.Movement;
import com.stock_service.model.Stock;
import com.stock_service.service.StockMovementService;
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

@RestController
@RequestMapping("/api/stocks")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    public StockMovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @PostMapping("/entries")
    public ResponseEntity<Movement> entry(@Valid @RequestBody StockEntryRequest request,
                                           @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(201).body(stockMovementService.recordEntry(request, jwt.getSubject()));
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @PostMapping("/exits")
    public ResponseEntity<Movement> exit(@Valid @RequestBody StockExitRequest request,
                                          @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(201).body(stockMovementService.recordExit(request, jwt.getSubject()));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/transfers")
    public ResponseEntity<Movement> transfer(@Valid @RequestBody StockTransferRequest request,
                                              @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(201).body(stockMovementService.recordTransfer(request, jwt.getSubject()));
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @GetMapping("/{productId}")
    public ResponseEntity<List<Stock>> getStock(@PathVariable Long productId) {
        return ResponseEntity.ok(stockMovementService.getStockByProduct(productId));
    }
}
