package com.web_app.client;

import com.web_app.client.dto.SupplierView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** CRUD suppliers via le gateway (name = "GATEWAY" resolu par Eureka, port reel sans importance). */
@FeignClient(name = "GATEWAY", contextId = "supplierClient", path = "/api/suppliers")
public interface SupplierClient {

    @GetMapping
    List<SupplierView> getAll();

    @GetMapping("/{id}")
    SupplierView getById(@PathVariable("id") Long id);

    @PostMapping
    SupplierView create(@RequestBody SupplierView body);

    @PutMapping("/{id}")
    SupplierView update(@PathVariable("id") Long id, @RequestBody SupplierView body);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") Long id);
}
