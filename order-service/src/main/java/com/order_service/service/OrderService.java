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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Cycle de vie d'une commande fournisseur :
 * COMMANDEE -> EXPEDIEE -> EN_LIVRAISON -> LIVREE (machine a etats stricte).
 * <p>
 * Une commande n'est modifiable / annulable que tant qu'elle est COMMANDEE :
 * une fois expediee, le fournisseur s'est engage, la modifier cote client
 * creerait une incoherence avec ce qu'il a reellement envoye.
 */
@Service
public class OrderService {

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

    @Transactional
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
        order.setSupplierId(resolveSupplierId(request, product));
        return orderRepository.save(order);
    }

    /**
     * Le fournisseur de la commande est celui du produit (source de verite :
     * stock-service). Si le client en precise un different, on refuse plutot
     * que d'enregistrer une commande incoherente.
     */
    private Long resolveSupplierId(CreateOrderRequest request, ProductSummary product) {
        Long productSupplierId = product.supplier() != null ? product.supplier().id() : null;
        if (productSupplierId == null) {
            if (request.supplierId() == null) {
                throw new IllegalArgumentException("Fournisseur inconnu pour ce produit : supplierId obligatoire");
            }
            return request.supplierId();
        }
        if (request.supplierId() != null && !request.supplierId().equals(productSupplierId)) {
            throw new IllegalArgumentException("Le fournisseur indique ne correspond pas au fournisseur du produit");
        }
        return productSupplierId;
    }

    @Transactional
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

    @Transactional
    public Order update(Long orderId, Integer quantity, LocalDate expectedDeliveryDate) {
        Order order = getById(orderId);
        ensureStillModifiable(order);
        order.setQuantity(quantity);
        order.setExpectedDeliveryDate(expectedDeliveryDate);
        return orderRepository.save(order);
    }

    @Transactional
    public void cancel(Long orderId) {
        Order order = getById(orderId);
        ensureStillModifiable(order);
        orderRepository.delete(order);
    }

    private void ensureStillModifiable(Order order) {
        if (order.getStatus() != OrderStatus.COMMANDEE) {
            throw new InvalidStatusTransitionException(
                    "Commande " + order.getId() + " deja " + order.getStatus()
                            + " : seule une commande au statut COMMANDEE peut etre modifiee ou annulee");
        }
    }

    @Transactional(readOnly = true)
    public List<Order> getAll() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    @Transactional(readOnly = true)
    public List<Order> getBySupplier(Long supplierId) {
        return orderRepository.findBySupplierIdOrderByOrderDateDesc(supplierId);
    }

    @Transactional(readOnly = true)
    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable : " + id));
    }
}
