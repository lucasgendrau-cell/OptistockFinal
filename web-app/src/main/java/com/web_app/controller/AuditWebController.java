package com.web_app.controller;

import com.web_app.client.AuditClient;
import com.web_app.client.dto.AuditLogView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.List;

/** Consultation du journal d'audit (MongoDB) par l'ADMIN, avec filtres. */
@Controller
@RequestMapping("/admin/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditWebController {

    private static final int MAX_ROWS = 300;

    private final AuditClient auditClient;

    public AuditWebController(AuditClient auditClient) {
        this.auditClient = auditClient;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String username,
                       @RequestParam(required = false) String action,
                       Model model) {
        List<AuditLogView> logs = (username == null || username.isBlank())
                ? auditClient.getAll()
                : auditClient.getByUser(username.trim());
        List<AuditLogView> filtered = logs.stream()
                .filter(l -> action == null || action.isBlank() || action.equals(l.action()))
                .sorted(Comparator.comparing(AuditLogView::timestamp, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(MAX_ROWS)
                .toList();
        model.addAttribute("logs", filtered);
        model.addAttribute("actions", logs.stream().map(AuditLogView::action).distinct().sorted().toList());
        model.addAttribute("username", username);
        model.addAttribute("action", action);
        return "audit";
    }
}
