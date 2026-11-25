package com.tarifplatformu.backend.dto;

public record RecipeIngredientResponse(
        Long id,
        Long ingredientId,
        String ingredientName,
        Double amount,
        String unit,
        Double estimateCalories
) {}
