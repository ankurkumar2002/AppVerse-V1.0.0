package com.appverse.app_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping; 
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "developerClient", url = "${app.services.developer.url}")
public interface DeveloperClient {

    @GetMapping("/api/developers/exists")
    boolean isDeveloperById(@RequestParam("id") String id);

    default boolean isDeveloperByIdFallback(String id, Throwable throwable) {
        System.err.println("Fallback for isDeveloperById triggered for id: " + id + ", error: " + throwable.getMessage());
        return false;
    }

    @GetMapping("/api/developers/exists/by-keycloak-id/{keycloakUserId}")
    boolean isDeveloperByKeycloakId(@PathVariable("keycloakUserId") String keycloakUserId);

    default boolean isDeveloperByKeycloakIdFallback(String keycloakUserId, Throwable throwable) {
        System.err.println("Fallback for isDeveloperByKeycloakId triggered for keycloakUserId: " + keycloakUserId + ", error: " + throwable.getMessage());
        return false;
    }
}
