package com.stock_service.repository;

import com.stock_service.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductIdAndLocationId(Long productId, Long locationId);

    List<Stock> findByProductId(Long productId);
}
