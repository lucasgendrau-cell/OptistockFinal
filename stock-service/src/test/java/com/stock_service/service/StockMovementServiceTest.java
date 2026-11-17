package com.stock_service.service;

import com.stock_service.dto.StockEntryRequest;
import com.stock_service.dto.StockExitRequest;
import com.stock_service.dto.StockTransferRequest;
import com.stock_service.exception.InsufficientStockException;
import com.stock_service.exception.ResourceNotFoundException;
import com.stock_service.model.Location;
import com.stock_service.model.Movement;
import com.stock_service.model.MovementType;
import com.stock_service.model.Product;
import com.stock_service.model.Stock;
import com.stock_service.repository.LocationRepository;
import com.stock_service.repository.MovementRepository;
import com.stock_service.repository.ProductRepository;
import com.stock_service.repository.StockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockMovementServiceTest {

    @Mock
    private StockRepository stockRepository;
    @Mock
    private MovementRepository movementRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private StockMovementService stockMovementService;

    private Product product;
    private Location locationA;
    private Location locationB;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setReference("VM8-042");
        product.setName("Vis M8");

        locationA = new Location();
        locationA.setId(10L);
        locationA.setName("Magasin A");

        locationB = new Location();
        locationB.setId(20L);
        locationB.setName("Magasin B");
    }

    @Test
    void entry_createsStockLine_whenNoneExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.empty());
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        Movement movement = stockMovementService.recordEntry(
                new StockEntryRequest(1L, 10L, 50, "Reception fournisseur"), "j.dupont");

        assertThat(movement.getType()).isEqualTo(MovementType.IN);
        assertThat(movement.getQuantity()).isEqualTo(50);
        assertThat(movement.getUsername()).isEqualTo("j.dupont");

        ArgumentCaptor<Stock> stockCaptor = ArgumentCaptor.forClass(Stock.class);
        verify(stockRepository).save(stockCaptor.capture());
        assertThat(stockCaptor.getValue().getQuantity()).isEqualTo(50);
    }

    @Test
    void entry_incrementsExistingStockLine() {
        Stock existing = new Stock();
        existing.setId(100L);
        existing.setProduct(product);
        existing.setLocation(locationA);
        existing.setQuantity(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.of(existing));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        stockMovementService.recordEntry(new StockEntryRequest(1L, 10L, 30, null), "j.dupont");

        assertThat(existing.getQuantity()).isEqualTo(50);
    }

    @Test
    void exit_succeeds_whenEnoughStock() {
        Stock existing = new Stock();
        existing.setProduct(product);
        existing.setLocation(locationA);
        existing.setQuantity(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.of(existing));
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        Movement movement = stockMovementService.recordExit(
                new StockExitRequest(1L, 10L, 5, "Commande client"), "e.martin");

        assertThat(existing.getQuantity()).isEqualTo(15);
        assertThat(movement.getType()).isEqualTo(MovementType.OUT);
    }

    @Test
    void exit_rejected_whenStockInsufficient() {
        // Cas explicitement demande dans le cahier : "stock insuffisant" doit etre refuse
        Stock existing = new Stock();
        existing.setProduct(product);
        existing.setLocation(locationA);
        existing.setQuantity(4);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> stockMovementService.recordExit(
                new StockExitRequest(1L, 10L, 10, "Commande client"), "e.martin"))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("insuffisant");

        assertThat(existing.getQuantity()).isEqualTo(4);
    }

    @Test
    void exit_rejected_whenNoStockLineForLocation() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockMovementService.recordExit(
                new StockExitRequest(1L, 10L, 1, null), "e.martin"))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void entry_rejected_whenProductUnknown() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> stockMovementService.recordEntry(
                new StockEntryRequest(99L, 10L, 5, null), "j.dupont"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void transfer_movesQuantityBetweenLocations() {
        Stock source = new Stock();
        source.setProduct(product);
        source.setLocation(locationA);
        source.setQuantity(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(locationRepository.findById(10L)).thenReturn(Optional.of(locationA));
        when(locationRepository.findById(20L)).thenReturn(Optional.of(locationB));
        when(stockRepository.findByProductIdAndLocationId(1L, 10L)).thenReturn(Optional.of(source));
        when(stockRepository.findByProductIdAndLocationId(1L, 20L)).thenReturn(Optional.empty());
        when(movementRepository.save(any(Movement.class))).thenAnswer(inv -> inv.getArgument(0));

        Movement movement = stockMovementService.recordTransfer(
                new StockTransferRequest(1L, 10L, 20L, 8), "j.dupont");

        assertThat(source.getQuantity()).isEqualTo(12);
        assertThat(movement.getType()).isEqualTo(MovementType.TRANSFER);
    }

    @Test
    void transfer_rejected_whenSourceAndDestinationIdentical() {
        assertThatThrownBy(() -> stockMovementService.recordTransfer(
                new StockTransferRequest(1L, 10L, 10L, 5), "j.dupont"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
