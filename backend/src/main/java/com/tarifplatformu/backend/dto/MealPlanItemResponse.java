package com.tarifplatformu.backend.dto;

import com.tarifplatformu.backend.entity.MealType;

import java.time.LocalDate;

public record MealPlanItemResponse(
        Long id,
        Long recipeId,
        String recipeTitle,
        String recipeImageUrl,
        Double recipeCalories,
        LocalDate plannedDate,
        MealType mealType
) {}