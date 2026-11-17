package com.order_service.service;

import com.order_service.client.StockServiceClient;
import com.order_service.client.dto.ProductSummary;
import com.order_service.dto.CreateOrderRequest;
import com.order_service.exception.InvalidStatusTransitionException;
import com.order_service.exception.ResourceNotFoundException;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private StockServiceClient stockServiceClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void create_succeeds_whenProductExistsInStockService() {
        when(stockServiceClient.getProduct(1L)).thenReturn(new ProductSummary(1L, "CB-042", "Courroie B-42"));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.create(new CreateOrderRequest(1L, 5L, 30, LocalDate.now().plusDays(7)));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMMANDEE);
        assertThat(order.getProductId()).isEqualTo(1L);
        assertThat(order.getSupplierId()).isEqualTo(5L);
    }

    @Test
    void create_rejected_whenProductUnknownInStockService() {
        when(stockServiceClient.getProduct(99L)).thenReturn(null);

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(99L, 5L, 10, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_rejected_whenStockServiceCallFails() {
        // Ne jamais faire confiance a un productId sans l'avoir verifie
        when(stockServiceClient.getProduct(1L)).thenThrow(new RuntimeException("stock-service indisponible"));

        assertThatThrownBy(() -> orderService.create(new CreateOrderRequest(1L, 5L, 10, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_allowsCommandeeToExpediee() {
        Order order = existingOrder(OrderStatus.COMMANDEE);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateStatus(1L, OrderStatus.EXPEDIEE);

        assertThat(updated.getStatus()).isEqualTo(OrderStatus.EXPEDIEE);
        assertThat(updated.getShippedDate()).isNotNull();
    }

    @Test
    void updateStatus_rejectsCommandeeToLivreeDirectly() {
        // Exemple explicitement cite dans le cahier : sauter des etapes doit etre refuse
        Order order = existingOrder(OrderStatus.COMMANDEE);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.LIVREE))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void updateStatus_rejectsAnyTransitionFromLivree() {
        Order order = existingOrder(OrderStatus.LIVREE);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, OrderStatus.EN_LIVRAISON))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void updateStatus_setsActualDeliveryDate_whenReachingLivree() {
        Order order = existingOrder(OrderStatus.EN_LIVRAISON);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateStatus(1L, OrderStatus.LIVREE);

        assertThat(updated.getActualDeliveryDate()).isNotNull();
    }

    private Order existingOrder(OrderStatus status) {
        Order order = new Order();
        order.setId(1L);
        order.setStatus(status);
        order.setQuantity(10);
        order.setProductId(1L);
        order.setSupplierId(5L);
        return order;
    }
}
