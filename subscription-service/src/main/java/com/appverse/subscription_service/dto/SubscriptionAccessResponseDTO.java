package com.appverse.subscription_service.dto;

import java.time.Instant;

import com.appverse.subscription_service.enums.UserSubscriptionStatus;

public record SubscriptionAccessResponseDTO(
    boolean hasAccess,
    UserSubscriptionStatus status,
    String message,
    String subscriptionId,
    String subscriptionPlanId,
    Instant expiresAt,
    Long daysRemaining
) {
    
}
