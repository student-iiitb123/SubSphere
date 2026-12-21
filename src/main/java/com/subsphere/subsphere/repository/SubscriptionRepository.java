package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.Subscription;
import com.subsphere.subsphere.entity.SubscriptionStatus;
import com.subsphere.subsphere.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {
    boolean existsByUser_IdAndStatus(
            Long userId,
            SubscriptionStatus status
    );
    Page<Subscription> findByUser_Id(
            Long userId,
            Pageable pageable
    );
    Optional<Subscription> findByUser_IdAndStatus(
            Long userId,
            SubscriptionStatus status
    );
    List<Subscription> findByStatusAndEndDateLessThanEqual(
            SubscriptionStatus status,
            Instant currentTime
    );
    boolean existsByUser_IdAndStatusIn(
            Long userId,
            List<SubscriptionStatus> statuses
    );


}