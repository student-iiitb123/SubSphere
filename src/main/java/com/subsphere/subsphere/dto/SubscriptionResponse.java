package com.subsphere.subsphere.dto;

import com.subsphere.subsphere.entity.BillingCycle;
import com.subsphere.subsphere.entity.SubscriptionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public class SubscriptionResponse {

    private Long id;
    private Long userId;
    private Long planId;
    private String planName;
    private SubscriptionStatus status;
    private BigDecimal priceSnapshot;
    private BillingCycle billingCycleSnapshot;
    private Instant startDate;
    private Instant endDate;
    private boolean autoRenew;
    private Instant createdAt;
    private Instant updatedAt;

    public SubscriptionResponse(
            Long id,
            Long userId,
            Long planId,
            String planName,
            SubscriptionStatus status,
            BigDecimal priceSnapshot,
            BillingCycle billingCycleSnapshot,
            Instant startDate,
            Instant endDate,
            boolean autoRenew,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.userId = userId;
        this.planId = planId;
        this.planName = planName;
        this.status = status;
        this.priceSnapshot = priceSnapshot;
        this.billingCycleSnapshot = billingCycleSnapshot;
        this.startDate = startDate;
        this.endDate = endDate;
        this.autoRenew = autoRenew;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public BigDecimal getPriceSnapshot() {
        return priceSnapshot;
    }

    public BillingCycle getBillingCycleSnapshot() {
        return billingCycleSnapshot;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}