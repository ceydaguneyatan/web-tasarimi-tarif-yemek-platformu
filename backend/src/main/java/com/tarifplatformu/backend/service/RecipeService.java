package com.tarifplatformu.backend.service;

import com.tarifplatformu.backend.dto.RecipeIngredientRequest;
import com.tarifplatformu.backend.dto.RecipeIngredientResponse;
import com.tarifplatformu.backend.dto.RecipeRequest;
import com.tarifplatformu.backend.dto.RecipeResponse;
import com.tarifplatformu.backend.entity.*;
import com.tarifplatformu.backend.repository.CategoryRepository;
import com.tarifplatformu.backend.repository.RecipeRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final SpoonacularService spoonacularService;

    @Transactional(readOnly = true)
    public List<RecipeResponse> getAllRecipes(Long categoryId, String search) {
        List<Recipe> recipes;
        if (categoryId != null) {
            recipes = recipeRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId);
        } else if (search != null && !search.isBlank()) {
            recipes = recipeRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(search.trim());
        } else {
            recipes = recipeRepository.findAllByOrderByCreatedAtDesc();
        }
        return recipes.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecipeResponse getRecipeById(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + id));
        return toResponse(recipe);
    }

    @Transactional
    public RecipeResponse createRecipe(RecipeRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException("Kategori bulunamadı: " + request.categoryId()));

        Recipe recipe = Recipe.builder()
                .user(author)
                .category(category)
                .title(request.title().trim())
                .description(request.description())
                .instructions(request.instructions())
                .prepTimeMinutes(request.prepTimeMinutes())
                .servings(request.servings())
                .imageUrl(request.imageUrl())
                .build();

        applyIngredientsAndNutrition(recipe, request.ingredients());
        Recipe saved = recipeRepository.save(recipe);
        return toResponse(saved);
    }

    @Transactional
    public RecipeResponse updateRecipe(Long id, RecipeRequest request, String username) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + id));
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));

        checkOwnerOrAdmin(recipe, currentUser);

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new EntityNotFoundException("Kategori bulunamadı: " + request.categoryId()));

        recipe.setCategory(category);
        recipe.setTitle(request.title().trim());
        recipe.setDescription(request.description());
        recipe.setInstructions(request.instructions());
        recipe.setPrepTimeMinutes(request.prepTimeMinutes());
        recipe.setServings(request.servings());
        recipe.setImageUrl(request.imageUrl());

        recipe.getRecipeIngredients().clear();
        applyIngredientsAndNutrition(recipe, request.ingredients());

        return toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public void deleteRecipe(Long id, String username) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + id));
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));

        checkOwnerOrAdmin(recipe, currentUser);
        recipeRepository.delete(recipe);
    }

    private void checkOwnerOrAdmin(Recipe recipe, User currentUser) {
        boolean isOwner = recipe.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Bu tarifi düzenleme veya silme yetkiniz yok.");
        }
    }

    private void applyIngredientsAndNutrition(Recipe recipe, List<RecipeIngredientRequest> ingredientRequests) {
        double totalCalories = 0.0, totalProtein = 0.0, totalCarbs = 0.0, totalFat = 0.0;

        if (ingredientRequests != null) {
            for (RecipeIngredientRequest req : ingredientRequests) {
                Ingredient ingredient = spoonacularService.getOrFetchIngredient(req.ingredientName());

                RecipeIngredient ri = RecipeIngredient.builder()
                        .recipe(recipe)
                        .ingredient(ingredient)
                        .amount(req.amount())
                        .unit(req.unit().trim())
                        .build();
                recipe.getRecipeIngredients().add(ri);

                double factor = calculate100gFactor(req.amount(), req.unit());
                totalCalories += safe(ingredient.getCaloriesPer100g()) * factor;
                totalProtein += safe(ingredient.getProteinPer100g()) * factor;
                totalCarbs += safe(ingredient.getCarbsPer100g()) * factor;
                totalFat += safe(ingredient.getFatPer100g()) * factor;
            }
        }

        recipe.setTotalCalories(round(totalCalories));
        recipe.setTotalProtein(round(totalProtein));
        recipe.setTotalCarbs(round(totalCarbs));
        recipe.setTotalFat(round(totalFat));
    }

    private double calculate100gFactor(double amount, String unit) {
        String u = unit.trim().toLowerCase(Locale.forLanguageTag("tr"));
        double grams = switch (u) {
            case "kg", "litre", "lt", "l" -> amount * 1000.0;
            case "adet" -> amount * 60.0;
            case "yemek kaşığı" -> amount * 15.0;
            case "çay kaşığı", "tatlı kaşığı" -> amount * 5.0;
            case "su bardağı" -> amount * 200.0;
            default -> amount; // gram, g, ml
        };
        return grams / 100.0;
    }

    public RecipeResponse toResponse(Recipe recipe) {
        List<RecipeIngredientResponse> ingredientResponses = recipe.getRecipeIngredients().stream()
                .map(ri -> {
                    double factor = calculate100gFactor(ri.getAmount(), ri.getUnit());
                    double estCal = round(safe(ri.getIngredient().getCaloriesPer100g()) * factor);
                    return new RecipeIngredientResponse(
                            ri.getId(),
                            ri.getIngredient().getId(),
                            ri.getIngredient().getName(),
                            ri.getAmount(),
                            ri.getUnit(),
                            estCal
                    );
                })
                .toList();

        double avgRating = recipe.getReviews().stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        return new RecipeResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstructions(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                recipe.getImageUrl(),
                recipe.getCategory().getId(),
                recipe.getCategory().getName(),
                recipe.getUser().getUsername(),
                recipe.getTotalCalories(),
                recipe.getTotalProtein(),
                recipe.getTotalCarbs(),
                recipe.getTotalFat(),
                round(avgRating),
                recipe.getReviews().size(),
                recipe.getFavorites().size(),
                recipe.getCreatedAt(),
                ingredientResponses
        );
    }

    private double safe(Double val) {
        return val == null ? 0.0 : val;
    }

    private double round(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
