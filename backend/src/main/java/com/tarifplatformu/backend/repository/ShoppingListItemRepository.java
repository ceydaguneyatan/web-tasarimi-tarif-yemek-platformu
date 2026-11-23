package com.tarifplatformu.backend.repository;

import com.tarifplatformu.backend.entity.ShoppingListItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {
    List<ShoppingListItem> findByUserIdOrderByPurchasedAscIdDesc(Long userId);
    List<ShoppingListItem> findByMealPlanId(Long mealPlanId);
}