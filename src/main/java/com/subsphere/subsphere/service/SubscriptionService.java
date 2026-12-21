package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.CreateSubscriptionRequest;
import com.subsphere.subsphere.dto.SubscriptionResponse;
import com.subsphere.subsphere.entity.Plan;
import com.subsphere.subsphere.entity.Subscription;
import com.subsphere.subsphere.entity.SubscriptionStatus;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.exception.*;
import com.subsphere.subsphere.repository.PlanRepository;
import com.subsphere.subsphere.repository.SubscriptionRepository;
import com.subsphere.subsphere.repository.UserRepository;
import com.subsphere.subsphere.security.CustomUserDetails;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionService {


    private final UserRepository userRepository;
    private  final PlanRepository planRepository;
    private  final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(UserRepository userRepository,PlanRepository planRepository,SubscriptionRepository subscriptionRepository){
        this.planRepository = planRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
    }
    private SubscriptionResponse mapToResponse(
            Subscription subscription) {

        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getId(),
                subscription.getPlan().getId(),
                subscription.getPlan().getName(),
                subscription.getStatus(),
                subscription.getPriceSnapshot(),
                subscription.getBillingCycleSnapshot(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.isAutoRenew(),
                subscription.getCreatedAt(),
                subscription.getUpdatedAt()
        );
    }

    @Transactional
    public SubscriptionResponse createSubscription(
            Long userId,
            CreateSubscriptionRequest request) {
        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new DisabledException("User account is disabled");
        }

        Plan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() ->
                        new PlanNotFoundException("Plan not found"));
        if (!plan.isActive()) {
            throw new InactivePlanException(
                    "This plan is currently unavailable");
        }
        if (subscriptionRepository.existsByUser_IdAndStatusIn(
                userId,
                List.of(
                        SubscriptionStatus.ACTIVE,
                        SubscriptionStatus.PENDING))) {

            throw new ActiveSubscriptionExistsException(
                    "User already has an active or pending subscription");
        }
         Subscription subscription = new Subscription();

        subscription.setUser(user);
        subscription.setPlan(plan);

        subscription.setStatus(SubscriptionStatus.PENDING);

        subscription.setPriceSnapshot(plan.getPrice());
        subscription.setBillingCycleSnapshot(plan.getBillingCycle());

        subscription.setAutoRenew(request.getAutoRenew());

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        return mapToResponse(savedSubscription);
    }


    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscriptionById(
            Long subscriptionId,
            CustomUserDetails userDetails) {

        Subscription s = subscriptionRepository
                .findById(subscriptionId)
                .orElseThrow(() ->
                        new SubscriptionNotFoundException(
                                "Subscription not found"));

        Long loggedInUserId = userDetails.getId();
        Long ownerId = s.getUser().getId();

        boolean isAdmin = userDetails.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !loggedInUserId.equals(ownerId)) {
            throw new AccessDeniedException("Access denied");
        }

        return mapToResponse(s);
    }
    }


