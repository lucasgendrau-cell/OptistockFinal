package com.web_app.client;

import com.web_app.client.dto.LocationView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** CRUD locations via le gateway (name = "GATEWAY" resolu par Eureka, port reel sans importance). */
@FeignClient(name = "GATEWAY", contextId = "locationClient", path = "/api/locations")
public interface LocationClient {

    @GetMapping
    List<LocationView> getAll();

    @GetMapping("/{id}")
    LocationView getById(@PathVariable("id") Long id);

    @PostMapping
    LocationView create(@RequestBody LocationView body);

    @PutMapping("/{id}")
    LocationView update(@PathVariable("id") Long id, @RequestBody LocationView body);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") Long id);
}
