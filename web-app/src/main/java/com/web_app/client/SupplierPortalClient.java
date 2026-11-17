package com.web_app.client;

import com.web_app.client.dto.MovementView;
import com.web_app.client.dto.ProductView;
import com.web_app.client.dto.RestockRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "supplierPortalClient", path = "/api/suppliers")
public interface SupplierPortalClient {

    @GetMapping("/{id}/products")
    List<ProductView> getProducts(@PathVariable("id") Long id);

    @GetMapping("/{id}/movements")
    List<MovementView> getMovements(@PathVariable("id") Long id);

    @PostMapping("/{id}/restock-request")
    void requestRestock(@PathVariable("id") Long id, @RequestBody RestockRequest request);
}
