package com.tarifplatformu.backend.service;

import com.tarifplatformu.backend.dto.*;
import com.tarifplatformu.backend.entity.*;
import com.tarifplatformu.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MealPlanService {

    private final MealPlanRepository mealPlanRepository;
    private final MealPlanItemRepository mealPlanItemRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<MealPlanResponse> getUserMealPlans(String username) {
        User user = getUser(username);
        return mealPlanRepository.findByUserIdOrderByWeekStartDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MealPlanResponse createMealPlan(MealPlanRequest request, String username) {
        User user = getUser(username);
        MealPlan plan = MealPlan.builder()
                .user(user)
                .title(request.title().trim())
                .weekStartDate(request.weekStartDate())
                .build();
        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional
    public MealPlanResponse addItemToPlan(Long planId, MealPlanItemRequest request, String username) {
        MealPlan plan = getOwnedPlan(planId, username);
        Recipe recipe = recipeRepository.findById(request.recipeId())
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + request.recipeId()));

        MealPlanItem item = MealPlanItem.builder()
                .mealPlan(plan)
                .recipe(recipe)
                .plannedDate(request.plannedDate())
                .mealType(request.mealType())
                .build();
        plan.getItems().add(item);

        return toResponse(mealPlanRepository.save(plan));
    }

    @Transactional
    public void removeItemFromPlan(Long itemId, String username) {
        MealPlanItem item = mealPlanItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Plan öğesi bulunamadı: " + itemId));
        if (!item.getMealPlan().getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bu plan öğesini silme yetkiniz yok.");
        }
        item.getMealPlan().getItems().remove(item);
        mealPlanItemRepository.delete(item);
    }

    @Transactional
    public void deleteMealPlan(Long planId, String username) {
        MealPlan plan = getOwnedPlan(planId, username);
        mealPlanRepository.delete(plan);
    }

    private MealPlan getOwnedPlan(Long planId, String username) {
        MealPlan plan = mealPlanRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFoundException("Yemek planı bulunamadı: " + planId));
        if (!plan.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bu yemek planına erişim yetkiniz yok.");
        }
        return plan;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
    }

    private MealPlanResponse toResponse(MealPlan plan) {
        List<MealPlanItemResponse> itemResponses = plan.getItems().stream()
                .map(i -> new MealPlanItemResponse(
                        i.getId(),
                        i.getRecipe().getId(),
                        i.getRecipe().getTitle(),
                        i.getRecipe().getImageUrl(),
                        i.getRecipe().getTotalCalories(),
                        i.getPlannedDate(),
                        i.getMealType()
                ))
                .toList();

        double totalCal = itemResponses.stream()
                .mapToDouble(i -> i.recipeCalories() == null ? 0.0 : i.recipeCalories())
                .sum();

        return new MealPlanResponse(
                plan.getId(),
                plan.getTitle(),
                plan.getWeekStartDate(),
                plan.getCreatedAt(),
                Math.round(totalCal * 10.0) / 10.0,
                itemResponses
        );
    }
}