package com.order_service.service;

import com.order_service.client.StockServiceClient;
import com.order_service.client.dto.ProductSummary;
import com.order_service.dto.CreateOrderRequest;
import com.order_service.exception.InvalidStatusTransitionException;
import com.order_service.exception.ResourceNotFoundException;
import com.order_service.model.Order;
import com.order_service.model.OrderStatus;
import com.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    /**
     * Transitions autorisees, dans cet ordre uniquement : une commande ne
     * peut pas sauter une etape (COMMANDEE -> LIVREE est refuse). LIVREE
     * n'a aucune transition sortante : c'est un etat final.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(OrderStatus.COMMANDEE, EnumSet.of(OrderStatus.EXPEDIEE));
        ALLOWED_TRANSITIONS.put(OrderStatus.EXPEDIEE, EnumSet.of(OrderStatus.EN_LIVRAISON));
        ALLOWED_TRANSITIONS.put(OrderStatus.EN_LIVRAISON, EnumSet.of(OrderStatus.LIVREE));
        ALLOWED_TRANSITIONS.put(OrderStatus.LIVREE, EnumSet.noneOf(OrderStatus.class));
    }

    private final OrderRepository orderRepository;
    private final StockServiceClient stockServiceClient;

    public OrderService(OrderRepository orderRepository, StockServiceClient stockServiceClient) {
        this.orderRepository = orderRepository;
        this.stockServiceClient = stockServiceClient;
    }

    public Order create(CreateOrderRequest request) {
        // Ne jamais faire confiance a un productId fourni par le frontend :
        // on verifie via Feign qu'il existe reellement dans stock-service.
        ProductSummary product;
        try {
            product = stockServiceClient.getProduct(request.productId());
        } catch (RuntimeException ex) {
            throw new ResourceNotFoundException("Produit introuvable dans stock-service : " + request.productId());
        }
        if (product == null) {
            throw new ResourceNotFoundException("Produit introuvable dans stock-service : " + request.productId());
        }

        Order order = new Order();
        order.setStatus(OrderStatus.COMMANDEE);
        order.setQuantity(request.quantity());
        order.setOrderDate(LocalDateTime.now());
        order.setExpectedDeliveryDate(request.expectedDeliveryDate());
        order.setProductId(request.productId());
        order.setSupplierId(request.supplierId());
        return orderRepository.save(order);
    }

    public Order updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = getById(orderId);

        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.get(order.getStatus());
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Transition refusee : " + order.getStatus() + " -> " + newStatus);
        }

        order.setStatus(newStatus);
        LocalDateTime now = LocalDateTime.now();
        if (newStatus == OrderStatus.EXPEDIEE) {
            order.setShippedDate(now);
        } else if (newStatus == OrderStatus.LIVREE) {
            order.setActualDeliveryDate(now);
        }
        return orderRepository.save(order);
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public List<Order> getBySupplier(Long supplierId) {
        return orderRepository.findBySupplierId(supplierId);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }
}
