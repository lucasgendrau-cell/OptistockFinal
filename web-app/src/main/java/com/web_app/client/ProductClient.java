package com.web_app.client;

import com.web_app.client.dto.CreateProductRequest;
import com.web_app.client.dto.ProductView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "productClient", path = "/api/products")
public interface ProductClient {

    @GetMapping
    List<ProductView> getAll();

    @GetMapping("/{id}")
    ProductView getById(@PathVariable("id") Long id);

    @PostMapping
    ProductView create(@RequestBody CreateProductRequest request);

    @PutMapping("/{id}")
    ProductView update(@PathVariable("id") Long id, @RequestBody CreateProductRequest request);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") Long id);
}
