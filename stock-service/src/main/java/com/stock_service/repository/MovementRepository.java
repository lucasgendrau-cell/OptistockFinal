package com.stock_service.repository;

import com.stock_service.model.Movement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findByProductIdOrderByMovementDateDesc(Long productId);

    List<Movement> findByProduct_Supplier_IdOrderByMovementDateDesc(Long supplierId);

    List<Movement> findAllByOrderByMovementDateDesc();
}
