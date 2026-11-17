package com.web_app.client;

import com.web_app.client.dto.MovementView;
import com.web_app.client.dto.StockEntryRequest;
import com.web_app.client.dto.StockExitRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "GATEWAY", contextId = "stockOpsClient", path = "/api/stocks")
public interface StockOpsClient {

    @PostMapping("/entries")
    MovementView entry(@RequestBody StockEntryRequest request);

    @PostMapping("/exits")
    MovementView exit(@RequestBody StockExitRequest request);
}
