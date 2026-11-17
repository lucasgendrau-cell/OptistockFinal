package com.web_app.controller;

import com.web_app.client.LocationClient;
import com.web_app.client.ProductClient;
import com.web_app.client.StockOpsClient;
import com.web_app.client.dto.StockEntryRequest;
import com.web_app.client.dto.StockExitRequest;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stock")
public class StockWebController {

    private final ProductClient productClient;
    private final LocationClient locationClient;
    private final StockOpsClient stockOpsClient;
    private final FeignErrorMessageExtractor errorMessageExtractor;

    public StockWebController(ProductClient productClient,
                               LocationClient locationClient,
                               StockOpsClient stockOpsClient,
                               FeignErrorMessageExtractor errorMessageExtractor) {
        this.productClient = productClient;
        this.locationClient = locationClient;
        this.stockOpsClient = stockOpsClient;
        this.errorMessageExtractor = errorMessageExtractor;
    }

    @GetMapping
    public String page(Model model) {
        model.addAttribute("products", productClient.getAll());
        model.addAttribute("locations", locationClient.getAll());
        return "stock";
    }

    @PostMapping("/entries")
    public String entry(@RequestParam Long productId,
                         @RequestParam Long locationId,
                         @RequestParam Integer quantity,
                         @RequestParam(required = false) String reason,
                         RedirectAttributes redirectAttributes) {
        try {
            stockOpsClient.entry(new StockEntryRequest(productId, locationId, quantity, reason));
            redirectAttributes.addFlashAttribute("success", "Entree enregistree");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/stock";
    }

    @PostMapping("/exits")
    public String exit(@RequestParam Long productId,
                        @RequestParam Long locationId,
                        @RequestParam Integer quantity,
                        @RequestParam(required = false) String reason,
                        RedirectAttributes redirectAttributes) {
        try {
            stockOpsClient.exit(new StockExitRequest(productId, locationId, quantity, reason));
            redirectAttributes.addFlashAttribute("success", "Sortie enregistree");
        } catch (FeignException ex) {
            redirectAttributes.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/stock";
    }
}
