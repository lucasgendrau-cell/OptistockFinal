package com.web_app.controller;

import com.web_app.client.MovementClient;
import com.web_app.client.ProductClient;
import com.web_app.client.dto.MovementView;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;

@Controller
public class DashboardController {

    private final ProductClient productClient;
    private final MovementClient movementClient;

    public DashboardController(ProductClient productClient, MovementClient movementClient) {
        this.productClient = productClient;
        this.movementClient = movementClient;
    }

    @GetMapping("/")
    public String root() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isFournisseur = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_FOURNISSEUR"));
        return isFournisseur ? "redirect:/orders" : "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        int productCount = productClient.getAll().size();

        List<MovementView> movements = movementClient.getAll();
        List<MovementView> recentMovements = movements.stream()
                .sorted(Comparator.comparing(MovementView::movementDate).reversed())
                .limit(10)
                .toList();

        model.addAttribute("productCount", productCount);
        model.addAttribute("movementCount", movements.size());
        model.addAttribute("recentMovements", recentMovements);
        return "dashboard";
    }
}
