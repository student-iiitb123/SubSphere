package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {


    Optional<User> findByemail(String email);


    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email,long id);

    Page<User> findByActiveTrue(org.springframework.data.domain.Pageable pageable);

    Page<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name,
            String email,
            Pageable pageable
    );
}
