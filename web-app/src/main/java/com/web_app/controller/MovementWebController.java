package com.web_app.controller;

import com.web_app.client.MovementClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;

@Controller
public class MovementWebController {

    private final MovementClient movementClient;

    public MovementWebController(MovementClient movementClient) {
        this.movementClient = movementClient;
    }

    @GetMapping("/movements")
    public String list(Model model) {
        var movements = movementClient.getAll().stream()
                .sorted(Comparator.comparing(m -> m.movementDate(), Comparator.reverseOrder()))
                .toList();
        model.addAttribute("movements", movements);
        return "movements";
    }
}
