package com.web_app.client;

import com.web_app.client.dto.CategoryView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "categoryClient", path = "/api/categories")
public interface CategoryClient {

    @GetMapping
    List<CategoryView> getAll();

    @PostMapping
    CategoryView create(@RequestBody CategoryView category);
}
