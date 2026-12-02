package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.dto.MealPlanItemRequest;
import com.tarifplatformu.backend.dto.MealPlanRequest;
import com.tarifplatformu.backend.dto.MealPlanResponse;
import com.tarifplatformu.backend.service.MealPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meal-plans")
@RequiredArgsConstructor
public class MealPlanController {

    private final MealPlanService mealPlanService;

    @GetMapping
    public List<MealPlanResponse> getMyPlans(Authentication authentication) {
        return mealPlanService.getUserMealPlans(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<MealPlanResponse> createPlan(
            @Valid @RequestBody MealPlanRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealPlanService.createMealPlan(request, authentication.getName()));
    }

    @PostMapping("/{planId}/items")
    public ResponseEntity<MealPlanResponse> addItem(
            @PathVariable Long planId,
            @Valid @RequestBody MealPlanItemRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealPlanService.addItemToPlan(planId, request, authentication.getName()));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long itemId, Authentication authentication) {
        mealPlanService.removeItemFromPlan(itemId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{planId}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long planId, Authentication authentication) {
        mealPlanService.deleteMealPlan(planId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}