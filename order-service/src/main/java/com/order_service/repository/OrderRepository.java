package com.order_service.repository;

import com.order_service.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findBySupplierId(Long supplierId);

    List<Order> findBySupplierIdOrderByOrderDateDesc(Long supplierId);

    List<Order> findAllByOrderByOrderDateDesc();
}
