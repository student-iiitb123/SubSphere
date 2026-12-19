package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.TokenFamily;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TokenFamilyRepository
        extends JpaRepository<TokenFamily, String>
{
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM TokenFamily f WHERE f.id = :id")
    Optional<TokenFamily> findByIdForUpdate(@Param("id") String id);

}