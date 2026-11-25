package com.tarifplatformu.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeResponse(
        Long id,
        String title,
        String description,
        String instructions,
        Integer prepTimeMinutes,
        Integer servings,
        String imageUrl,
        Long categoryId,
        String categoryName,
        String authorUsername,
        Double totalCalories,
        Double totalProtein,
        Double totalCarbs,
        Double totalFat,
        Double averageRating,
        Integer reviewCount,
        Integer favoriteCount,
        LocalDateTime createdAt,
        List<RecipeIngredientResponse> ingredients
) {}
