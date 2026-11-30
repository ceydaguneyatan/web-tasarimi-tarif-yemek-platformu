package com.tarifplatformu.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record MealPlanResponse(
        Long id,
        String title,
        LocalDate weekStartDate,
        LocalDateTime createdAt,
        Double totalWeeklyCalories,
        List<MealPlanItemResponse> items
) {}