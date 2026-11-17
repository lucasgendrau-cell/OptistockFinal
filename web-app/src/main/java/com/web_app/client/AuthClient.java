package com.web_app.client;

import com.web_app.client.dto.LoginRequest;
import com.web_app.client.dto.LoginResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "GATEWAY", contextId = "authClient", path = "/api/auth")
public interface AuthClient {

    @PostMapping("/login")
    LoginResponse login(@RequestBody LoginRequest request);
}
