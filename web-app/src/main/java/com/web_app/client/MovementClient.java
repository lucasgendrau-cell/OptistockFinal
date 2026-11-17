package com.web_app.client;

import com.web_app.client.dto.MovementView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "movementClient", path = "/api/movements")
public interface MovementClient {

    @GetMapping
    List<MovementView> getAll();
}
