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

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr");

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
        if (plan.getUser() == null || !plan.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Bu yemek planı için alışveriş listesi oluşturma yetkiniz yok.");
        }

        // Aynı plan için daha önce oluşturulmuş liste varsa yenilemek için temizle
        if (plan.getShoppingListItems() != null) {
            plan.getShoppingListItems().clear();
            mealPlanRepository.saveAndFlush(plan);
        }

        // Aynı malzeme + normalize edilmiş aynı birimleri toplayarak birleştir
        Map<String, ShoppingListItem> aggregated = new LinkedHashMap<>();

        if (plan.getItems() != null) {
            for (MealPlanItem planItem : plan.getItems()) {
                if (planItem == null || planItem.getRecipe() == null || planItem.getRecipe().getRecipeIngredients() == null) {
                    continue;
                }
                for (RecipeIngredient ri : planItem.getRecipe().getRecipeIngredients()) {
                    if (ri == null || ri.getIngredient() == null || ri.getAmount() == null || ri.getAmount() <= 0) {
                        continue;
                    }

                    Ingredient ing = ri.getIngredient();
                    NormalizedUnit norm = normalizeForShoppingList(ri.getAmount(), ri.getUnit());
                    String key = ing.getId() + "_" + norm.unit();

                    aggregated.compute(key, (k, existing) -> {
                        if (existing == null) {
                            return ShoppingListItem.builder()
                                    .user(user)
                                    .mealPlan(plan)
                                    .ingredient(ing)
                                    .itemName(ing.getName())
                                    .amount(round2(norm.amount()))
                                    .unit(norm.unit())
                                    .purchased(false)
                                    .build();
                        } else {
                            existing.setAmount(round2(existing.getAmount() + norm.amount()));
                            return existing;
                        }
                    });
                }
            }
        }

        if (plan.getShoppingListItems() != null) {
            plan.getShoppingListItems().addAll(aggregated.values());
        }
        mealPlanRepository.save(plan);

        return getUserShoppingList(username);
    }

    @Transactional
    public ShoppingListItemResponse addManualItem(ShoppingListItemRequest request, String username) {
        if (request == null || request.itemName() == null || request.itemName().isBlank()) {
            throw new IllegalArgumentException("Ürün adı boş olamaz.");
        }
        if (request.amount() == null || request.amount() <= 0) {
            throw new IllegalArgumentException("Miktar 0'dan büyük olmalıdır.");
        }

        User user = getUser(username);
        NormalizedUnit norm = normalizeForShoppingList(request.amount(), request.unit());

        ShoppingListItem item = ShoppingListItem.builder()
                .user(user)
                .itemName(request.itemName().trim())
                .amount(round2(norm.amount()))
                .unit(norm.unit())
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
        if (item.getMealPlan() != null && item.getMealPlan().getShoppingListItems() != null) {
            item.getMealPlan().getShoppingListItems().remove(item);
        }
        shoppingListItemRepository.delete(item);
    }

    @Transactional
    public void clearPurchased(String username) {
        User user = getUser(username);
        shoppingListItemRepository.deletePurchasedByUserId(user.getId());
    }

    @Transactional
    public void clearAll(String username) {
        User user = getUser(username);
        shoppingListItemRepository.deleteAllByUserId(user.getId());
    }

    private NormalizedUnit normalizeForShoppingList(double amount, String rawUnit) {
        String u = (rawUnit == null || rawUnit.isBlank())
                ? "adet"
                : rawUnit.trim().toLowerCase(TR_LOCALE);

        return switch (u) {
            case "kg", "kilogram", "kılogram" -> new NormalizedUnit(amount * 1000.0, "gram");
            case "g", "gr", "gram" -> new NormalizedUnit(amount, "gram");
            case "l", "lt", "litre", "lıtre" -> new NormalizedUnit(amount * 1000.0, "ml");
            case "ml", "mililitre", "mılılıtre" -> new NormalizedUnit(amount, "ml");
            case "yk" -> new NormalizedUnit(amount, "yemek kaşığı");
            case "tk" -> new NormalizedUnit(amount, "tatlı kaşığı");
            case "çk" -> new NormalizedUnit(amount, "çay kaşığı");
            case "sb" -> new NormalizedUnit(amount, "su bardağı");
            case "çb" -> new NormalizedUnit(amount, "çay bardağı");
            case "tane" -> new NormalizedUnit(amount, "adet");
            default -> new NormalizedUnit(amount, u);
        };
    }

    private record NormalizedUnit(double amount, String unit) {}

    private ShoppingListItem getOwnedItem(Long itemId, String username) {
        User user = getUser(username);
        ShoppingListItem item = shoppingListItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("Alışveriş öğesi bulunamadı: " + itemId));
        if (item.getUser() == null || !item.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Bu öğeyi değiştirme yetkiniz yok.");
        }
        return item;
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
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