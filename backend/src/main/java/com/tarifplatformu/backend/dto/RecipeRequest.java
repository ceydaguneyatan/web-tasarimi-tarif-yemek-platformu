package com.tarifplatformu.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record RecipeRequest(
        @NotBlank(message = "Tarif başlığı zorunludur") String title, String description,
        @NotBlank(message = "Hazırlanış adımları zorunludur") String instructions,
        @NotNull(message = "Hazırlık süresi zorunludur") @Positive Integer prepTimeMinutes,
        @NotNull(message = "Porsiyon sayısı zorunludur") @Positive Integer servings,
        @NotNull(message = "Kategori seçimi zorunludur") Long categoryId, String imageUrl,
        @Valid List<RecipeIngredientRequest> ingredients
) {}
