package com.appverse.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.appverse.order_service.dto.AppDetails;

@FeignClient(name = "app-service", url = "${app.services.application.url}")
public interface AppServiceClient {

    @GetMapping("/api/apps/internal/{id}")
    AppDetails getAppDetails(@PathVariable("id") String applicationId);
    
}
