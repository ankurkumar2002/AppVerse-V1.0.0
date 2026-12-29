package com.appverse.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.appverse.order_service.dto.CartResponse;

@FeignClient(name="cart-service", url = "${app.services.cart.url}")
public interface CartServiceClient {
    @DeleteMapping("/api/v1/carts/internal/clearcart/{userId}")
    CartResponse clearMyCartInternal(@PathVariable("userId") String userId);
}
