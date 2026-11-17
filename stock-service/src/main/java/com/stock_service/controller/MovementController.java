package com.stock_service.controller;

import com.stock_service.model.Movement;
import com.stock_service.service.StockMovementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/movements")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class MovementController {

    private final StockMovementService stockMovementService;

    public MovementController(StockMovementService stockMovementService) {
        this.stockMovementService = stockMovementService;
    }

    @GetMapping
    public ResponseEntity<List<Movement>> getAll() {
        return ResponseEntity.ok(stockMovementService.getAllMovements());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<List<Movement>> getByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(stockMovementService.getMovementsByProduct(productId));
    }
}
