package com.tarifplatformu.backend.dto;

public record ShoppingListItemResponse(
        Long id,
        Long mealPlanId,
        Long ingredientId,
        String itemName,
        Double amount,
        String unit,
        Boolean purchased
) {}