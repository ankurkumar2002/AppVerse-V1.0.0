package com.appverse.subscription_service.services.serviceImpl;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.appverse.subscription_service.dto.CreateUserSubscriptionRequest;
import com.appverse.subscription_service.dto.SubscriptionAccessResponseDTO;
import com.appverse.subscription_service.dto.SubscriptionCheckRequest;
import com.appverse.subscription_service.dto.UserSubscriptionResponse;
import com.appverse.subscription_service.enums.SubscriptionPlanStatus;
import com.appverse.subscription_service.enums.UserSubscriptionStatus;
import com.appverse.subscription_service.exception.ResourceNotFoundException;
import com.appverse.subscription_service.exception.SubscriptionActionNotAllowedException;
import com.appverse.subscription_service.mapper.SubscriptionMapper;
import com.appverse.subscription_service.model.SubscriptionPlan;
import com.appverse.subscription_service.model.UserSubscription;
import com.appverse.subscription_service.repository.SubscriptionPlanRepository;
import com.appverse.subscription_service.repository.UserSubscriptionRepository;
import com.appverse.subscription_service.services.UserSubscriptionService;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;

@Service
public class UserSubscriptionServiceImpl implements UserSubscriptionService {
        // private static final Logger log =
        // LoggerFactory.getLogger(UserSubscriptionServiceImpl.class);
        private final UserSubscriptionRepository subscriptionRepository;
        private final SubscriptionPlanRepository planRepository;
        private final SubscriptionMapper mapper;

        public UserSubscriptionServiceImpl(UserSubscriptionRepository subscriptionRepository,
                        SubscriptionPlanRepository planRepository,
                        SubscriptionMapper mapper) {
                this.subscriptionRepository = subscriptionRepository;
                this.planRepository = planRepository;
                this.mapper = mapper;
        }

        @Override
        @CacheEvict(value = "subscriptionsByUser", key = "#userId")
        @Transactional
        public UserSubscriptionResponse subscribeUser(String userId, CreateUserSubscriptionRequest request) {

                SubscriptionPlan plan = planRepository
                                .findByIdAndStatus(request.subscriptionPlanId(), SubscriptionPlanStatus.ACTIVE)
                                .orElseThrow(() -> new ResourceNotFoundException("Plan not active"));

                boolean exists = subscriptionRepository
                                .existsByUserIdAndSubscriptionPlanIdAndStatus(
                                                userId, plan.getId(), UserSubscriptionStatus.ACTIVE);

                if (exists) {
                        throw new SubscriptionActionNotAllowedException("Already subscribed");
                }

                Instant now = Instant.now();

                UserSubscription sub = UserSubscription.builder()
                                .userId(userId)
                                .subscriptionPlanId(plan.getId())
                                .status(plan.getTrialPeriodDays() > 0
                                                ? UserSubscriptionStatus.TRIALING
                                                : UserSubscriptionStatus.ACTIVE)
                                .startDate(now)
                                .currentPeriodStartDate(now)
                                .currentPeriodEndDate(now.plus(plan.getTrialPeriodDays(), ChronoUnit.DAYS))
                                .autoRenew(true)
                                .build();

                return mapper.toUserSubscriptionResponse(subscriptionRepository.save(sub));
        }

        @Override
        @CacheEvict(value = "subscriptionsByUser", key = "#userId")
        @Transactional
        public UserSubscriptionResponse cancelUserSubscription(String userId, String subscriptionId, String reason) {

                UserSubscription sub = subscriptionRepository
                                .findByIdAndUserId(subscriptionId, userId)
                                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

                sub.setStatus(UserSubscriptionStatus.CANCELLED);
                sub.setCancelledAt(Instant.now());
                sub.setAutoRenew(false);
                sub.setCancellationReason(reason);

                return mapper.toUserSubscriptionResponse(subscriptionRepository.save(sub));
        }

        @Override
        @Cacheable(value = "subscriptionsByUser", key = "#userId")
        public List<UserSubscriptionResponse> getUserSubscriptions(String userId) {
                return subscriptionRepository.findByUserIdOrderByStartDateDesc(userId)
                                .stream()
                                .map(mapper::toUserSubscriptionResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public SubscriptionAccessResponseDTO checkSubscriptionStatus(SubscriptionCheckRequest request) {
                Optional<UserSubscription> optionalSub = subscriptionRepository
                                .findTopByUserIdAndApplicationIdOrderByCurrentPeriodEndDateDesc(
                                                request.userId(), request.applicationId());

                if (optionalSub.isEmpty()) {
                        return new SubscriptionAccessResponseDTO(
                                        false, null, "No subscription found", null, null, null, 0L);
                }

                UserSubscription sub = optionalSub.get();
                Instant now = Instant.now();

                switch (sub.getStatus()) {
                        case PENDING_INITIAL_PAYMENT:
                                return new SubscriptionAccessResponseDTO(false, sub.getStatus(), "Payment is pending",
                                                sub.getId(), sub.getSubscriptionPlanId(), null, 0L);
                        case PAST_DUE:
                        case UNPAID:
                                return new SubscriptionAccessResponseDTO(false, sub.getStatus(),
                                                "Payment pending or failed", sub.getId(), sub.getSubscriptionPlanId(),
                                                null, 0L);
                        case INCOMPLETE:
                                return new SubscriptionAccessResponseDTO(false, sub.getStatus(),
                                                "Payment setup incomplete", sub.getId(), sub.getSubscriptionPlanId(),
                                                null, 0L);
                        case PAUSED:
                                return new SubscriptionAccessResponseDTO(false, sub.getStatus(),
                                                "Subscription is paused", sub.getId(), sub.getSubscriptionPlanId(),
                                                sub.getCurrentPeriodEndDate(), daysLeft(sub.getCurrentPeriodEndDate()));
                        case EXPIRED:
                        case SYSTEM_CANCELLED:
                                return new SubscriptionAccessResponseDTO(false, sub.getStatus(),
                                                "Subscription has ended", sub.getId(), sub.getSubscriptionPlanId(),
                                                sub.getCurrentPeriodEndDate(), 0L);
                        default:
                                break;
                }

                Instant expirationDate = (sub.getStatus() == UserSubscriptionStatus.TRIALING)
                                ? sub.getTrialEndDate()
                                : sub.getCurrentPeriodEndDate();

                if (expirationDate == null || expirationDate.isBefore(now)) {
                        return new SubscriptionAccessResponseDTO(
                                        false,
                                        UserSubscriptionStatus.EXPIRED,
                                        "Subscription or trial period has ended",
                                        sub.getId(),
                                        sub.getSubscriptionPlanId(),
                                        expirationDate,
                                        0L);
                }

                String message = (sub.getStatus() == UserSubscriptionStatus.CANCELLED)
                                ? "Subscription cancelled, but access is active until period ends"
                                : (sub.getStatus() == UserSubscriptionStatus.TRIALING)
                                                ? "User is under trial period"
                                                : "Subscription is active";

                return new SubscriptionAccessResponseDTO(
                                true,
                                sub.getStatus(),
                                message,
                                sub.getId(),
                                sub.getSubscriptionPlanId(),
                                expirationDate,
                                daysLeft(expirationDate));
        }

        private long daysLeft(Instant instant) {
                if (instant == null) {
                        return 0L;
                }

                return Math.max(0L, ChronoUnit.DAYS.between(Instant.now(), instant));
        }

}
