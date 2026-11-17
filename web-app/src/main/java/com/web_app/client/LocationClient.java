package com.web_app.client;

import com.web_app.client.dto.LocationView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "locationClient", path = "/api/locations")
public interface LocationClient {

    @GetMapping
    List<LocationView> getAll();

    @PostMapping
    LocationView create(@RequestBody LocationView location);
}
