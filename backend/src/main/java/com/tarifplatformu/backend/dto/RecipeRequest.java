package com.tarifplatformu.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecipeRequest(
        @NotBlank(message = "Tarif başlığı zorunludur")
        @Size(max = 150, message = "Tarif başlığı en fazla 150 karakter olabilir")
        String title,

        String description,

        @NotBlank(message = "Hazırlanış adımları zorunludur")
        String instructions,

        @NotNull(message = "Hazırlık süresi zorunludur")
        @Positive(message = "Hazırlık süresi 0'dan büyük olmalıdır")
        Integer prepTimeMinutes,

        @NotNull(message = "Porsiyon sayısı zorunludur")
        @Positive(message = "Porsiyon sayısı 0'dan büyük olmalıdır")
        Integer servings,

        @NotNull(message = "Kategori seçimi zorunludur")
        Long categoryId,

        @Size(max = 500, message = "Görsel URL'si en fazla 500 karakter olabilir")
        String imageUrl,

        @Valid
        List<RecipeIngredientRequest> ingredients
) {}