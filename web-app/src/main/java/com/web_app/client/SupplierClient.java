package com.web_app.client;

import com.web_app.client.dto.SupplierView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "supplierClient", path = "/api/suppliers")
public interface SupplierClient {

    @GetMapping
    List<SupplierView> getAll();

    @PostMapping
    SupplierView create(@RequestBody SupplierView supplier);
}
