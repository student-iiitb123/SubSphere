package com.subsphere.subsphere.controller;

import com.subsphere.subsphere.dto.CreateSubscriptionRequest;
import com.subsphere.subsphere.dto.SubscriptionResponse;
import com.subsphere.subsphere.security.CustomUserDetails;
import com.subsphere.subsphere.service.SubscriptionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {


    private static final Logger log = LoggerFactory.getLogger(SubscriptionController.class);
    private final  SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService){
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateSubscriptionRequest request) {

        Long userId = userDetails.getId();

        SubscriptionResponse response =
                subscriptionService.createSubscription(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionResponse> getSubscriptionById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        SubscriptionResponse response =
                subscriptionService.getSubscriptionById(id, userDetails);
        return  ResponseEntity.status(response);
    }
}