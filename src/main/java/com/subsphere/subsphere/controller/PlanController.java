package com.subsphere.subsphere.controller;

import com.subsphere.subsphere.dto.PlanRequest;
import com.subsphere.subsphere.dto.PlanResponse;
import com.subsphere.subsphere.dto.UserResponse;
import com.subsphere.subsphere.entity.Plan;
import com.subsphere.subsphere.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService){
        this.planService = planService;
    }

    @PostMapping("/api/plans")
    public ResponseEntity<PlanResponse> createPlan(@RequestBody @Valid  PlanRequest request) {

        PlanResponse savedPlan = planService.createPlan(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedPlan);
    }

    @GetMapping("/api/plans")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {

        List<PlanResponse> plans = planService.getAllPlans();

        return ResponseEntity.ok(plans);
    }

    @GetMapping("/api/plans/{id}")
    public ResponseEntity<PlanResponse> getPlanById(
            @PathVariable("id") Long id) {

        PlanResponse plan =  planService.getPlanById(id);
      return ResponseEntity.ok(plan);
    }


    @PutMapping("/api/plans/{id}")
    public ResponseEntity<PlanResponse> updatePlan(
            @PathVariable("id") Long id,
            @Valid @RequestBody PlanRequest request) {

        PlanResponse updatedPlan = planService.updatePlan(id, request);

        return ResponseEntity.ok(updatedPlan);
    }



    @GetMapping("/api/plans/paginated")
    public ResponseEntity<Page<PlanResponse>> getPaginatedPlans(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "true") boolean activeOnly) throws IllegalAccessException{

        Page<PlanResponse> result = planService.getPaginatedPlans(
                page, size, sortBy, direction, activeOnly
        );

        return ResponseEntity.ok(result);
    }


    @DeleteMapping("/api/plans/{id}")
    public ResponseEntity<Void> deactivatePlan(
            @PathVariable Long id) {

        // Call deactivatePlan service
         planService.deactivatePlan(id);
        // Return HTTP 204 No Content
        return ResponseEntity.noContent().build();

    }


}

