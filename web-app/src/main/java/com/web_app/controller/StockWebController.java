package com.web_app.controller;

import com.web_app.client.LocationClient;
import com.web_app.client.ProductClient;
import com.web_app.client.StockOpsClient;
import com.web_app.client.dto.StockAdjustmentRequest;
import com.web_app.client.dto.StockEntryRequest;
import com.web_app.client.dto.StockExitRequest;
import com.web_app.client.dto.StockTransferRequest;
import com.web_app.client.dto.StockView;
import com.web_app.util.FeignErrorMessageExtractor;
import feign.FeignException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/**
 * Etat du stock par emplacement + operations : entree, sortie (tous les
 * roles internes), transfert et inventaire (MANAGER/ADMIN).
 */
@Controller
@RequestMapping("/stock")
@PreAuthorize("hasAnyRole('EMPLOYE','MANAGER','ADMIN')")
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
        List<StockView> stocks = stockOpsClient.getAll().stream()
                .sorted(Comparator.comparing((StockView s) -> s.product().reference())
                        .thenComparing(s -> s.location().name()))
                .toList();
        model.addAttribute("stocks", stocks);
        model.addAttribute("products", productClient.getAll());
        model.addAttribute("locations", locationClient.getAll());
        return "stock";
    }

    @PostMapping("/entries")
    public String entry(@RequestParam Long productId, @RequestParam Long locationId,
                        @RequestParam Integer quantity, @RequestParam(required = false) String reason,
                        RedirectAttributes ra) {
        return run(ra, "Entrée enregistrée",
                () -> stockOpsClient.entry(new StockEntryRequest(productId, locationId, quantity, reason)));
    }

    @PostMapping("/exits")
    public String exit(@RequestParam Long productId, @RequestParam Long locationId,
                       @RequestParam Integer quantity, @RequestParam(required = false) String reason,
                       RedirectAttributes ra) {
        return run(ra, "Sortie enregistrée",
                () -> stockOpsClient.exit(new StockExitRequest(productId, locationId, quantity, reason)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/transfers")
    public String transfer(@RequestParam Long productId, @RequestParam Long fromLocationId,
                           @RequestParam Long toLocationId, @RequestParam Integer quantity,
                           RedirectAttributes ra) {
        return run(ra, "Transfert enregistré",
                () -> stockOpsClient.transfer(new StockTransferRequest(productId, fromLocationId, toLocationId, quantity)));
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping("/adjustments")
    public String adjust(@RequestParam Long productId, @RequestParam Long locationId,
                         @RequestParam Integer newQuantity, @RequestParam(required = false) String reason,
                         RedirectAttributes ra) {
        return run(ra, "Inventaire enregistré",
                () -> stockOpsClient.adjust(new StockAdjustmentRequest(productId, locationId, newQuantity, reason)));
    }

    private String run(RedirectAttributes ra, String successMessage, Runnable action) {
        try {
            action.run();
            ra.addFlashAttribute("success", successMessage);
        } catch (FeignException ex) {
            ra.addFlashAttribute("error", errorMessageExtractor.extract(ex));
        }
        return "redirect:/stock";
    }
}
