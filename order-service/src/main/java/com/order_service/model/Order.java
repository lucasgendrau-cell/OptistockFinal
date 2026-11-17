package com.order_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * productId/supplierId : references LOGIQUES vers stock-service (pas de FK
 * physique, base separee). productId verifie via Feign a la creation
 * (StockServiceClient).
 * <p>
 * Table "purchase_order" et non "order" : ORDER est un mot reserve SQL
 * (ORDER BY). Sans @Table, Hibernate tente CREATE TABLE order (...) qui
 * echoue sous PostgreSQL : toute la page Commandes tombait en erreur.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "purchase_order")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.COMMANDEE;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    private LocalDateTime shippedDate;

    private LocalDate expectedDeliveryDate;

    private LocalDateTime actualDeliveryDate;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Long supplierId;
}
