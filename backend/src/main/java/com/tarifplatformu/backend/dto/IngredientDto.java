package com.tarifplatformu.backend.dto;

public record IngredientDto(
        Long id,
        String name,
        Long spoonacularId,
        Double caloriesPer100g,
        Double proteinPer100g,
        Double carbsPer100g,
        Double fatPer100g
) {}
