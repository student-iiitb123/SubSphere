package com.subsphere.subsphere.service;


import com.subsphere.subsphere.dto.PlanRequest;
import com.subsphere.subsphere.dto.PlanResponse;
import com.subsphere.subsphere.entity.Plan;
import com.subsphere.subsphere.exception.DuplicatePlanException;
import com.subsphere.subsphere.exception.PlanNotFoundException;
import com.subsphere.subsphere.repository.PlanRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository){
        this.planRepository = planRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    //create plan service api
    public PlanResponse createPlan(PlanRequest request) {
        boolean check = planRepository.existsByName(request.getName());
        if(check){
            throw new RuntimeException("Plan already exist");
        }
        Plan plan = new Plan();

        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());
        plan.setActive(true);

        Plan savedPlan = planRepository.save(plan);

        return mapToResponse(savedPlan);
    }



        //mapping to Response
        private PlanResponse mapToResponse(Plan plan){
            return new PlanResponse(
                    plan.getId(),
                    plan.getName(),
                    plan.getDescription(),
                    plan.getPrice(),
                    plan.getBillingCycle(),
                    plan.isActive(),
                    plan.getCreatedAt(),
                    plan.getUpdatedAt()

            );
        }


    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public List<PlanResponse> getAllPlans(){
       List<Plan> plan = planRepository.findAll();
         return plan.stream()
                 .map(plan1 -> mapToResponse(plan1))
                         .toList();



    }




    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public PlanResponse getPlanById(Long id) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new PlanNotFoundException(
                        "Plan not found with id: " + id));

        return mapToResponse(plan);
    }



    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public PlanResponse updatePlan(Long id, PlanRequest request) {
        Plan plan = planRepository.findById(id)
                .orElseThrow(() ->
                        new PlanNotFoundException(
                                "Plan not found with ID: " + id));

        if (planRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new DuplicatePlanException("Plan already exists");
        }

        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());

        return mapToResponse(plan);
    }






    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public Page<PlanResponse> getPaginatedPlans(
            int page,
            int size,
            String sortBy,
            String direction,
            boolean isActive) throws IllegalAccessException {

        if(page<0 ){
            throw new IllegalArgumentException("Page cannot be negative");
        }
        if(size <1 || size >100){
            throw new IllegalArgumentException("size should be in between 1 to 100");
        }

        Set<String> allowedFields = Set.of("id", "name", "price");

        if (!allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException("cannot sort by this method");

        }


        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {

            sort = Sort.by(sortBy).ascending();

        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(sortBy).descending();
        } else {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }
        Pageable pageable = PageRequest.of(page,size,sort);
        Page<Plan> plans;

        if (isActive) {
            plans = planRepository.findByActiveTrue(pageable);
        } else {
            plans = planRepository.findAll(pageable);
        }

        return plans.map(this::mapToResponse);




    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deactivatePlan(Long id) {

        Optional<Plan> plan = planRepository.findById(id);
        if (!plan.isPresent()) {
            throw new PlanNotFoundException(
                    "Plan ID not found: " + id);
        }
        plan.get().setActive(false);
    }

}
