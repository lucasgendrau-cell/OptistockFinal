package com.order_service.service;

import com.order_service.client.StockServiceClient;
import com.order_service.client.dto.ProductSummary;
import com.order_service.dto.CreateOrderRequest;
import com.order_service.exception.InvalidStatusTransitionException;
import com.order_service.model.Order;
import com.order_service.model.OrderStatus;
import com.order_service.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Regles ajoutees : fournisseur deduit du produit, modification/annulation limitees a COMMANDEE. */
@ExtendWith(MockitoExtension.class)
class OrderLifecycleTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private StockServiceClient stockServiceClient;
    @InjectMocks
    private OrderService orderService;

    private static Order order(OrderStatus status) {
        Order order = new Order();
        order.setId(7L);
        order.setStatus(status);
        order.setQuantity(10);
        order.setProductId(1L);
        order.setSupplierId(3L);
        return order;
    }

    @Test
    void create_deducesSupplierFromProduct_whenNotProvided() {
        when(stockServiceClient.getProduct(1L)).thenReturn(
                new ProductSummary(1L, "CB-042", "Courroie", new ProductSummary.SupplierRef(3L, "Acme")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order created = orderService.create(new CreateOrderRequest(1L, null, 5, null));

        assertThat(created.getSupplierId()).isEqualTo(3L);
    }

    @Test
    void create_rejected_whenSupplierDoesNotMatchProduct() {
        when(stockServiceClient.getProduct(1L)).thenReturn(
                new ProductSummary(1L, "CB-042", "Courroie", new ProductSummary.SupplierRef(3L, "Acme")));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, 9L, 5, null)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void create_rejected_whenNoSupplierAnywhere() {
        when(stockServiceClient.getProduct(1L)).thenReturn(new ProductSummary(1L, "CB-042", "Courroie"));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, null, 5, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void update_allowed_whileCommandee() {
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order(OrderStatus.COMMANDEE)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.update(7L, 25, LocalDate.of(2030, 1, 1));

        assertThat(updated.getQuantity()).isEqualTo(25);
        assertThat(updated.getExpectedDeliveryDate()).isEqualTo(LocalDate.of(2030, 1, 1));
    }

    @Test
    void update_rejected_onceShipped() {
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order(OrderStatus.EXPEDIEE)));

        assertThatThrownBy(() -> orderService.update(7L, 25, null))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void cancel_deletes_whileCommandee() {
        Order order = order(OrderStatus.COMMANDEE);
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order));

        orderService.cancel(7L);

        verify(orderRepository).delete(order);
    }

    @Test
    void cancel_rejected_onceDelivered() {
        when(orderRepository.findById(7L)).thenReturn(Optional.of(order(OrderStatus.LIVREE)));

        assertThatThrownBy(() -> orderService.cancel(7L))
                .isInstanceOf(InvalidStatusTransitionException.class);
        verify(orderRepository, never()).delete(any());
    }
}
