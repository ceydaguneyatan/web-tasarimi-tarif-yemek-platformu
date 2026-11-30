package com.tarifplatformu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MealPlanRequest(
        @NotBlank(message = "Plan başlığı zorunludur") String title,
        @NotNull(message = "Başlangıç tarihi zorunludur") LocalDate weekStartDate
) {}