package com.web_app.controller;

import com.web_app.client.MessagingClient;
import com.web_app.client.MovementClient;
import com.web_app.client.OrderClient;
import com.web_app.client.ProductClient;
import com.web_app.client.StockOpsClient;
import com.web_app.client.dto.ConversationView;
import com.web_app.client.dto.MovementView;
import com.web_app.client.dto.OrderView;
import com.web_app.client.dto.ProductView;
import com.web_app.client.dto.StockView;
import com.web_app.security.CurrentUser;
import feign.FeignException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tableau de bord : indicateurs cles, alertes de stock sous le seuil minimum
 * (avec raccourci "Commander"), commandes en cours / en retard (MANAGER et
 * ADMIN), messages non lus et derniers mouvements.
 */
@Controller
public class DashboardController {

    private final ProductClient productClient;
    private final MovementClient movementClient;
    private final StockOpsClient stockOpsClient;
    private final OrderClient orderClient;
    private final MessagingClient messagingClient;

    public DashboardController(ProductClient productClient, MovementClient movementClient,
                               StockOpsClient stockOpsClient, OrderClient orderClient,
                               MessagingClient messagingClient) {
        this.productClient = productClient;
        this.movementClient = movementClient;
        this.stockOpsClient = stockOpsClient;
        this.orderClient = orderClient;
        this.messagingClient = messagingClient;
    }

    @GetMapping("/")
    public String root() {
        return "FOURNISSEUR".equals(CurrentUser.role()) ? "redirect:/portail" : "redirect:/dashboard";
    }

    /** Ligne d'alerte : produit dont le stock total est sous le seuil minimum. */
    public record LowStock(ProductView product, int quantity) {
    }

    @PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<ProductView> products = productClient.getAll();
        List<MovementView> movements = movementClient.getAll();
        List<StockView> stocks = stockOpsClient.getAll();

        Map<Long, Integer> totals = stocks.stream()
                .collect(Collectors.groupingBy(s -> s.product().id(), Collectors.summingInt(StockView::quantity)));
        List<LowStock> lowStock = products.stream()
                .map(p -> new LowStock(p, totals.getOrDefault(p.id(), 0)))
                .filter(l -> l.quantity() < l.product().minimumQuantity())
                .sorted(Comparator.comparingInt(LowStock::quantity))
                .toList();

        LocalDate today = LocalDate.now();
        model.addAttribute("productCount", products.size());
        model.addAttribute("totalUnits", totals.values().stream().mapToInt(Integer::intValue).sum());
        model.addAttribute("movementCount", movements.size());
        model.addAttribute("movementsToday", movements.stream()
                .filter(m -> m.movementDate() != null && m.movementDate().toLocalDate().equals(today)).count());
        model.addAttribute("lowStock", lowStock);
        model.addAttribute("recentMovements", movements.stream()
                .sorted(Comparator.comparing(MovementView::movementDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(8)
                .toList());

        if (CurrentUser.hasAnyRole("MANAGER", "ADMIN")) {
            List<OrderView> orders = orderClient.getAll();
            List<OrderView> open = orders.stream().filter(o -> !"LIVREE".equals(o.status())).toList();
            model.addAttribute("openOrders", open.size());
            model.addAttribute("lateOrders", open.stream()
                    .filter(o -> o.expectedDeliveryDate() != null && o.expectedDeliveryDate().isBefore(today))
                    .count());
        }
        model.addAttribute("unreadMessages", unreadMessages());
        return "dashboard";
    }

    private long unreadMessages() {
        try {
            return messagingClient.getConversations().stream().mapToLong(ConversationView::unreadCount).sum();
        } catch (FeignException ex) {
            return 0; // la messagerie ne doit pas empecher l'affichage du tableau de bord
        }
    }
}
