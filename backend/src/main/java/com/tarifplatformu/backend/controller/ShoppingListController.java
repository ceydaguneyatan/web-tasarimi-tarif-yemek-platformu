package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.dto.ShoppingListItemRequest;
import com.tarifplatformu.backend.dto.ShoppingListItemResponse;
import com.tarifplatformu.backend.service.ShoppingListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shopping-list")
@RequiredArgsConstructor
public class ShoppingListController {

    private final ShoppingListService shoppingListService;

    @GetMapping
    public List<ShoppingListItemResponse> getMyShoppingList(Authentication authentication) {
        return shoppingListService.getUserShoppingList(authentication.getName());
    }

    @PostMapping("/generate/{mealPlanId}")
    public List<ShoppingListItemResponse> generateFromPlan(
            @PathVariable Long mealPlanId,
            Authentication authentication) {
        return shoppingListService.generateFromMealPlan(mealPlanId, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<ShoppingListItemResponse> addManualItem(
            @Valid @RequestBody ShoppingListItemRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shoppingListService.addManualItem(request, authentication.getName()));
    }

    @PatchMapping("/{itemId}/toggle")
    public ShoppingListItemResponse toggleItem(@PathVariable Long itemId, Authentication authentication) {
        return shoppingListService.togglePurchased(itemId, authentication.getName());
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId, Authentication authentication) {
        shoppingListService.deleteItem(itemId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/purchased")
    public ResponseEntity<Void> clearPurchased(Authentication authentication) {
        shoppingListService.clearPurchased(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/all")
    public ResponseEntity<Void> clearAll(Authentication authentication) {
        shoppingListService.clearAll(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}