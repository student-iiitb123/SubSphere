package com.subsphere.subsphere.repository;

import com.subsphere.subsphere.entity.Plan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan,Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

 

    Page<Plan> findByActiveTrue(Pageable pageable);
}
