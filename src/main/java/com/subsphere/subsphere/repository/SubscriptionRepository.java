package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.Subscription;
import com.subsphere.subsphere.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {
    boolean existsByUser_IdAndStatus(
            Long userId,
            SubscriptionStatus status
    );
}