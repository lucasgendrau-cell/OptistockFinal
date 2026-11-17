package com.stock_service.service;

import com.stock_service.dto.StockAdjustmentRequest;
import com.stock_service.model.Location;
import com.stock_service.model.Movement;
import com.stock_service.model.MovementType;
import com.stock_service.model.Product;
import com.stock_service.model.Stock;
import com.stock_service.repository.LocationRepository;
import com.stock_service.repository.MovementRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.repository.StockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Inventaire : la quantite est REMPLACEE et l'ecart est trace dans un mouvement ADJUSTMENT. */
@ExtendWith(MockitoExtension.class)
class StockAdjustmentTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private MovementRepository movementRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private LocationRepository locationRepository;
    @InjectMocks
    private StockMovementService service;

    @Test
    void adjustment_replacesQuantity_andRecordsAbsoluteGap() {
        Product product = new Product();
        product.setId(1L);
        product.setReference("VM8-042");
        Location location = new Location(1L, "Entrepot A", null);
        Stock stock = new Stock(1L, 120, product, location);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(1L)).thenReturn(Optional.of(location));
        when(stockRepository.findByProductIdAndLocationId(1L, 1L)).thenReturn(Optional.of(stock));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        Movement movement = service.recordAdjustment(new StockAdjustmentRequest(1L, 1L, 100, "comptage"), "manager");

        assertThat(stock.getQuantity()).isEqualTo(100);
        assertThat(movement.getType()).isEqualTo(MovementType.ADJUSTMENT);
        assertThat(movement.getQuantity()).isEqualTo(20);
        assertThat(movement.getReason()).contains("120 -> 100").contains("comptage");
        assertThat(movement.getUsername()).isEqualTo("manager");
    }

    @Test
    void adjustment_createsStockLine_whenNoneExists() {
        Product product = new Product();
        product.setId(2L);
        Location location = new Location(3L, "Atelier", null);
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(3L)).thenReturn(Optional.of(location));
        when(stockRepository.findByProductIdAndLocationId(2L, 3L)).thenReturn(Optional.empty());
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        Movement movement = service.recordAdjustment(new StockAdjustmentRequest(2L, 3L, 7, null), "admin");

        assertThat(movement.getQuantity()).isEqualTo(7);
        assertThat(movement.getReason()).isEqualTo("Inventaire Atelier : 0 -> 7");
    }
}
