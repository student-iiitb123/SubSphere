package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revoked = true " +
            "WHERE r.familyId = :familyId")
    int revokeTokenFamily(@Param("familyId") String familyId);

    @Query("SELECT r.familyId FROM RefreshToken r " +
            "WHERE r.tokenHash = :tokenHash")
    Optional<String> findFamilyIdByTokenHash(
            @Param("tokenHash") String tokenHash);
}
