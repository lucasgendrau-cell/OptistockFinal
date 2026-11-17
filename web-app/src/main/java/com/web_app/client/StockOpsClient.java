package com.web_app.client;

import com.web_app.client.dto.MovementView;
import com.web_app.client.dto.StockAdjustmentRequest;
import com.web_app.client.dto.StockEntryRequest;
import com.web_app.client.dto.StockExitRequest;
import com.web_app.client.dto.StockTransferRequest;
import com.web_app.client.dto.StockView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** Operations de stock : chaque appel genere un mouvement trace cote stock-service. */
@FeignClient(name = "GATEWAY", contextId = "stockOpsClient", path = "/api/stocks")
public interface StockOpsClient {

    @GetMapping
    List<StockView> getAll();

    @PostMapping("/entries")
    MovementView entry(@RequestBody StockEntryRequest request);

    @PostMapping("/exits")
    MovementView exit(@RequestBody StockExitRequest request);

    @PostMapping("/transfers")
    MovementView transfer(@RequestBody StockTransferRequest request);

    @PostMapping("/adjustments")
    MovementView adjust(@RequestBody StockAdjustmentRequest request);
}
