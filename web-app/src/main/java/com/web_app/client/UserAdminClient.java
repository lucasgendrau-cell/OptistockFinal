package com.web_app.client;

import com.web_app.client.dto.CreateUserRequest;
import com.web_app.client.dto.UpdateEnabledRequest;
import com.web_app.client.dto.UserView;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "GATEWAY", contextId = "userAdminClient", path = "/api/auth/users")
public interface UserAdminClient {

    @GetMapping
    List<UserView> getAll();

    @PostMapping
    UserView create(@RequestBody CreateUserRequest request);

    @PutMapping("/{id}/enabled")
    UserView setEnabled(@PathVariable("id") Long id, @RequestBody UpdateEnabledRequest request);
}
