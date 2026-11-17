package com.web_app.controller;

import com.web_app.client.MovementClient;
import com.web_app.client.dto.MovementView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Historique des mouvements (lecture seule : un mouvement est une trace
 * d'audit, il ne se modifie ni ne se supprime ; une erreur se corrige par un
 * nouveau mouvement, par exemple un inventaire).
 */
@Controller
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
public class MovementWebController {

    private final MovementClient movementClient;

    public MovementWebController(MovementClient movementClient) {
        this.movementClient = movementClient;
    }

    @GetMapping("/movements")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String type,
                       Model model) {
        String search = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<MovementView> movements = movementClient.getAll().stream()
                .filter(m -> type == null || type.isBlank() || type.equals(m.type()))
                .filter(m -> search.isEmpty() || (m.product() != null
                        && (m.product().reference().toLowerCase(Locale.ROOT).contains(search)
                        || m.product().name().toLowerCase(Locale.ROOT).contains(search))))
                .sorted(Comparator.comparing(MovementView::movementDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        model.addAttribute("movements", movements);
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        return "movements";
    }
}
