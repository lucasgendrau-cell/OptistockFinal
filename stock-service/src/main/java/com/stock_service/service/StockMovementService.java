package com.stock_service.service;

import com.stock_service.dto.StockAdjustmentRequest;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Toute modification de stock passe par ici (jamais un UPDATE direct depuis
 * un controller) : chaque entree/sortie/transfert cree systematiquement un
 * Movement, conformement au cahier ("Entree stock -> Creation mouvement ->
 * Modification stock").
 */
@Service
public class StockMovementService {

    private final StockRepository stockRepository;
    private final MovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;

    public StockMovementService(StockRepository stockRepository,
                                 MovementRepository movementRepository,
                                 ProductRepository productRepository,
                                 LocationRepository locationRepository) {
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
    }

    @Transactional
    public Movement recordEntry(StockEntryRequest request, String username) {
        Product product = getProduct(request.productId());
        Location location = getLocation(request.locationId());

        Stock stock = findOrCreateStock(product, location);
        stock.setQuantity(stock.getQuantity() + request.quantity());
        stockRepository.save(stock);

        return saveMovement(MovementType.IN, request.quantity(), request.reason(), product, username);
    }

    @Transactional
    public Movement recordExit(StockExitRequest request, String username) {
        Product product = getProduct(request.productId());
        Location location = getLocation(request.locationId());

        Stock stock = stockRepository.findByProductIdAndLocationId(product.getId(), location.getId())
                .orElseThrow(() -> new InsufficientStockException(
                        "Aucun stock enregistre pour " + product.getReference() + " a cet emplacement"));

        ensureSufficient(stock, request.quantity(), product.getReference());

        stock.setQuantity(stock.getQuantity() - request.quantity());
        stockRepository.save(stock);

        return saveMovement(MovementType.OUT, request.quantity(), request.reason(), product, username);
    }

    @Transactional
    public Movement recordTransfer(StockTransferRequest request, String username) {
        if (request.fromLocationId().equals(request.toLocationId())) {
            throw new IllegalArgumentException("L'emplacement source et l'emplacement destination doivent etre differents");
        }

        Product product = getProduct(request.productId());
        Location from = getLocation(request.fromLocationId());
        Location to = getLocation(request.toLocationId());

        Stock source = stockRepository.findByProductIdAndLocationId(product.getId(), from.getId())
                .orElseThrow(() -> new InsufficientStockException(
                        "Aucun stock enregistre pour " + product.getReference() + " a l'emplacement source"));

        ensureSufficient(source, request.quantity(), product.getReference());

        source.setQuantity(source.getQuantity() - request.quantity());
        stockRepository.save(source);

        Stock destination = findOrCreateStock(product, to);
        destination.setQuantity(destination.getQuantity() + request.quantity());
        stockRepository.save(destination);

        String reason = "Transfert de " + from.getName() + " vers " + to.getName();
        return saveMovement(MovementType.TRANSFER, request.quantity(), reason, product, username);
    }

    /**
     * Inventaire : remplace la quantite d'un emplacement par la quantite
     * reellement comptee. Le mouvement ADJUSTMENT enregistre l'ecart absolu
     * et la raison (ancienne -> nouvelle quantite) pour l'audit.
     */
    @Transactional
    public Movement recordAdjustment(StockAdjustmentRequest request, String username) {
        Product product = getProduct(request.productId());
        Location location = getLocation(request.locationId());
        Stock stock = findOrCreateStock(product, location);
        int previous = stock.getQuantity();
        stock.setQuantity(request.newQuantity());
        stockRepository.save(stock);
        String reason = "Inventaire " + location.getName() + " : " + previous + " -> " + request.newQuantity()
                + (request.reason() == null || request.reason().isBlank() ? "" : " (" + request.reason() + ")");
        return saveMovement(MovementType.ADJUSTMENT, Math.abs(request.newQuantity() - previous), reason, product, username);
    }

    @Transactional(readOnly = true)
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public List<Stock> getStockByProduct(Long productId) {
        return stockRepository.findByProductId(productId);
    }

    public List<Movement> getMovementsByProduct(Long productId) {
        return movementRepository.findByProductIdOrderByMovementDateDesc(productId);
    }

    public List<Movement> getAllMovements() {
        return movementRepository.findAllByOrderByMovementDateDesc();
    }

    private void ensureSufficient(Stock stock, Integer requestedQuantity, String productReference) {
        if (stock.getQuantity() < requestedQuantity) {
            throw new InsufficientStockException(
                    "Stock insuffisant pour " + productReference
                            + " : disponible " + stock.getQuantity() + ", demande " + requestedQuantity);
        }
    }

    private Stock findOrCreateStock(Product product, Location location) {
        return stockRepository.findByProductIdAndLocationId(product.getId(), location.getId())
                .orElseGet(() -> {
                    Stock stock = new Stock();
                    stock.setProduct(product);
                    stock.setLocation(location);
                    stock.setQuantity(0);
                    return stock;
                });
    }

    private Movement saveMovement(MovementType type, Integer quantity, String reason, Product product, String username) {
        Movement movement = new Movement();
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setMovementDate(LocalDateTime.now());
        movement.setReason(reason);
        movement.setProduct(product);
        movement.setUsername(username);
        return movementRepository.save(movement);
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable : " + id));
    }

    private Location getLocation(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emplacement introuvable : " + id));
    }
}
