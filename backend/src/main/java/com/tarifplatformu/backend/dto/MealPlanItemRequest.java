package com.tarifplatformu.backend.dto;

import com.tarifplatformu.backend.entity.MealType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MealPlanItemRequest(
        @NotNull(message = "Tarif seçimi zorunludur") Long recipeId,
        @NotNull(message = "Tarih zorunludur") LocalDate plannedDate,
        @NotNull(message = "Öğün tipi zorunludur") MealType mealType
) {}