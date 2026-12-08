package com.tarifplatformu.backend.repository;

import com.tarifplatformu.backend.entity.ShoppingListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShoppingListItemRepository extends JpaRepository<ShoppingListItem, Long> {
    List<ShoppingListItem> findByUserIdOrderByPurchasedAscIdDesc(Long userId);
    List<ShoppingListItem> findByMealPlanId(Long mealPlanId);

    @Modifying
    @Query("DELETE FROM ShoppingListItem s WHERE s.user.id = :userId AND s.purchased = true")
    void deletePurchasedByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM ShoppingListItem s WHERE s.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}