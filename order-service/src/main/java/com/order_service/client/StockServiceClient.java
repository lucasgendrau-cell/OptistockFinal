package com.order_service.client;

import com.order_service.client.dto.ProductSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client Feign declaratif vers stock-service. Le nom "STOCK-SERVICE" est
 * resolu via Eureka (le meme nom que spring.application.name de
 * stock-service, tel qu'enregistre aupres du registre) : pas d'URL en dur.
 */
@FeignClient(name = "STOCK-SERVICE")
public interface StockServiceClient {

    @GetMapping("/api/products/{id}")
    ProductSummary getProduct(@PathVariable("id") Long id);
}
