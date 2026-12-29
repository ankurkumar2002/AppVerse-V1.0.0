package com.appverse.api_gateway.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "userClient", url = "${app.services.user.url}")
public interface UserClient {

    @GetMapping("/api/v1/users/internal/exists/{keycloakUserId}")
    Map<String, Boolean> checkUserExists(
        @PathVariable String keycloakUserId
    );
}
