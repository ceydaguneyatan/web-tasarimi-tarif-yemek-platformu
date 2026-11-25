package com.tarifplatformu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RecipeIngredientRequest(
        @NotBlank(message = "Malzeme adı boş olamaz") String ingredientName,
        @NotNull(message = "Miktar boş olamaz") @Positive(message = "Miktar 0'dan büyük olmalıdır") Double amount,
        @NotBlank(message = "Birim boş olamaz") String unit
) {}
