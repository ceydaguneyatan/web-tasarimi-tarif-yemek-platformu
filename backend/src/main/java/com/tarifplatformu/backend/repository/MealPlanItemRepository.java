package com.tarifplatformu.backend.repository;

import com.tarifplatformu.backend.entity.MealPlanItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealPlanItemRepository extends JpaRepository<MealPlanItem, Long> {
    List<MealPlanItem> findByMealPlanIdOrderByPlannedDateAsc(Long mealPlanId);
}