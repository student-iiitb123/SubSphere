package com.subsphere.subsphere.dto;

import com.subsphere.subsphere.entity.BillingCycle;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PlanResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final BillingCycle billingCycle;
    private final boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PlanResponse(Long id, String name,
                        String description, BigDecimal price,
                        BillingCycle billingCycle, boolean active,LocalDateTime createdAt,
                        LocalDateTime updatedAt) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.billingCycle = billingCycle;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public boolean isActive() {
        return active;
    }
}