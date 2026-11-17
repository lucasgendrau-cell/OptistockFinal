package com.web_app.client;

import com.web_app.client.dto.CategoryView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/** CRUD categories via le gateway (name = "GATEWAY" resolu par Eureka, port reel sans importance). */
@FeignClient(name = "GATEWAY", contextId = "categoryClient", path = "/api/categories")
public interface CategoryClient {

    @GetMapping
    List<CategoryView> getAll();

    @GetMapping("/{id}")
    CategoryView getById(@PathVariable("id") Long id);

    @PostMapping
    CategoryView create(@RequestBody CategoryView body);

    @PutMapping("/{id}")
    CategoryView update(@PathVariable("id") Long id, @RequestBody CategoryView body);

    @DeleteMapping("/{id}")
    void delete(@PathVariable("id") Long id);
}
