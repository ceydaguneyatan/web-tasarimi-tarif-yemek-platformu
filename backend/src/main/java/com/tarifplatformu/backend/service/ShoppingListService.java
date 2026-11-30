package com.tarifplatformu.backend.service;

import com.tarifplatformu.backend.dto.ShoppingListItemRequest;
import com.tarifplatformu.backend.dto.ShoppingListItemResponse;
import com.tarifplatformu.backend.entity.*;
import com.tarifplatformu.backend.repository.MealPlanRepository;
import com.tarifplatformu.backend.repository.ShoppingListItemRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ShoppingListService {

    private final ShoppingListItemRepository shoppingListItemRepository;
    private final MealPlanRepository mealPlanRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ShoppingListItemResponse> getUserShoppingList(String username) {
        User user = getUser(username);
        return shoppingListItemRepository.findByUserIdOrderByPurchasedAscIdDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<ShoppingListItemResponse> generateFromMealPlan(Long mealPlanId, String username) {
        User user = getUser(username);
        MealPlan plan = mealPlanRepository.findById(mealPlanId)
                .orElseThrow(() -> new EntityNotFoundException("Yemek planı bulunamadı: " + mealPlanId));
        if (!plan.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Bu yemek planı için alışveriş listesi oluşturma yetkiniz yok.");
        }

        // Aynı plan için daha önce oluşturulmuş liste varsa yenilemek için temizle
        plan.getShoppingListItems().clear();
        mealPlanRepository.saveAndFlush(plan);

        // Aynı malzeme + aynı birimleri toplayarak birleştir
        Map<String, ShoppingListItem> aggregated = new LinkedHashMap<>();

        for (MealPlanItem planItem : plan.getItems()) {
            for (RecipeIngredient ri : planItem.getRecipe().getRecipeIngredients()) {
                Ingredient ing = ri.getIngredient();
                String normalizedUnit = ri.getUnit().trim().toLowerCase(Locale.forLanguageTag("tr"));
                String key = ing.getId() + "_" + normalizedUnit;

                aggregated.compute(key, (k, existing) -> {
                    // Malzeme daha önce eklenmemişse
                    if (existing == null) {
                        return ShoppingListItem.builder()
                                .user(user)
                                .mealPlan(plan)
                                .ingredient(ing)
                                .itemName(ing.getName())
                                .amount(ri.getAmount())
                                .unit(ri.getUnit().trim())
                                .purchased(false)
                                .build();
                    } else {
                        existing.setAmount(Math.round((existing.getAmount() + ri.getAmount()) * 100.0) / 100.0);
                        return existing;
                    }
                });
            }
        }

        plan.getShoppingListItems().addAll(aggregated.values());
        mealPlanRepository.save(plan);

        return getUserShoppingList(username);
    }

    @Transactional
    public ShoppingListItemResponse addManualItem(ShoppingListItemRequest request, String username) {
        User user = getUser(username);
        ShoppingListItem item = ShoppingListItem.builder()
                .user(user)
                .itemName(request.itemName().trim())
                .amount(request.amount())
                .unit(request.unit().trim())
                .purchased(false)
                .build();
        return toResponse(shoppingListItemRepository.save(item));
    }

    @Transactional
    public ShoppingListItemResponse togglePurchased(Long itemId, String username) {
        ShoppingListItem item = getOwnedItem(itemId, username);
        item.setPurchased(!Boolean.TRUE.equals(item.getPurchased()));
        return toResponse(shoppingListItemRepository.save(item));
    }

    @Transactional
    public void deleteItem(Long itemId, String username) {
        ShoppingListItem item = getOwnedItem(itemId, username);
        if (item.getMealPlan() != null) {
            item.getMealPlan().getShoppingListItems().remove(item);
        }
        shoppingListItemRepository.delete(item);
    }

    private ShoppingListItem getOwnedItem(Long itemId, String username) {
        ShoppingListItem item = shoppingListItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Alışveriş öğesi bulunamadı: " + itemId));
        if (!item.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bu öğeyi değiştirme yetkiniz yok.");
        }
        return item;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
    }

    private ShoppingListItemResponse toResponse(ShoppingListItem item) {
        return new ShoppingListItemResponse(
                item.getId(),
                item.getMealPlan() != null ? item.getMealPlan().getId() : null,
                item.getIngredient() != null ? item.getIngredient().getId() : null,
                item.getItemName(),
                item.getAmount(),
                item.getUnit(),
                item.getPurchased()
        );
    }
}