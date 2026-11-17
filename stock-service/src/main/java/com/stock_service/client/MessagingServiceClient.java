package com.stock_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "MESSAGING-SERVICE", contextId = "stockMessagingClient")
public interface MessagingServiceClient {

    @PostMapping("/api/messages")
    void send(@RequestBody Map<String, Object> request);
}
