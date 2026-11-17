package com.web_app.client;

import com.web_app.client.dto.CreateOrderRequest;
import com.web_app.client.dto.OrderView;
import com.web_app.client.dto.UpdateOrderRequest;
import com.web_app.client.dto.UpdateOrderStatusRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "orderClient", path = "/api/orders")
public interface OrderClient {

    @GetMapping
    List<OrderView> getAll();

    @GetMapping("/{id}")
    OrderView getById(@PathVariable("id") Long id);

    @GetMapping("/supplier/{supplierId}")
    List<OrderView> getBySupplier(@PathVariable("supplierId") Long supplierId);

    @PostMapping
    OrderView create(@RequestBody CreateOrderRequest request);

    @PutMapping("/{id}")
    OrderView update(@PathVariable("id") Long id, @RequestBody UpdateOrderRequest request);

    @PutMapping("/{id}/status")
    OrderView updateStatus(@PathVariable("id") Long id, @RequestBody UpdateOrderStatusRequest request);

    @DeleteMapping("/{id}")
    void cancel(@PathVariable("id") Long id);
}
