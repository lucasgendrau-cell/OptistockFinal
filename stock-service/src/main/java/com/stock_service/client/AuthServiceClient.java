package com.stock_service.client;

import com.stock_service.client.dto.UserSummary;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "AUTH-SERVICE", contextId = "stockAuthClient")
public interface AuthServiceClient {

    @GetMapping("/api/auth/users/by-supplier/{supplierId}")
    UserSummary getUserBySupplier(@PathVariable("supplierId") Long supplierId);
}
