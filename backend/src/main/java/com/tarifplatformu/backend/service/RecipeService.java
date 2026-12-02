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

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr");

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final SpoonacularService spoonacularService;

    @Transactional(readOnly = true)
    public List<RecipeResponse> getAllRecipes(Long categoryId, String search) {
        boolean hasCategory = categoryId != null;
        boolean hasSearch = search != null && !search.isBlank();

        List<Recipe> recipes;
        if (hasCategory && hasSearch) {
            recipes = recipeRepository.findByCategoryIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(
                    categoryId, search.trim());
        } else if (hasCategory) {
            recipes = recipeRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId);
        } else if (hasSearch) {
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
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Tarif başlığı boş olamaz.");
        }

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
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("Tarif başlığı boş olamaz.");
        }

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
        recipeRepository.saveAndFlush(recipe);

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
        boolean isOwner = recipe.getUser() != null && recipe.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Bu tarifi düzenleme veya silme yetkiniz yok.");
        }
    }

    private void applyIngredientsAndNutrition(Recipe recipe, List<RecipeIngredientRequest> ingredientRequests) {
        double totalCalories = 0.0, totalProtein = 0.0, totalCarbs = 0.0, totalFat = 0.0;

        if (ingredientRequests != null) {
            for (RecipeIngredientRequest req : ingredientRequests) {
                if (req == null || req.ingredientName() == null || req.ingredientName().isBlank()) {
                    throw new IllegalArgumentException("Malzeme adı boş olamaz.");
                }
                if (req.amount() == null || req.amount() <= 0) {
                    throw new IllegalArgumentException("Malzeme miktarı 0'dan büyük olmalıdır: " + req.ingredientName());
                }

                String unit = (req.unit() == null || req.unit().isBlank()) ? "gram" : req.unit().trim();
                Ingredient ingredient = spoonacularService.getOrFetchIngredient(req.ingredientName().trim());
                if (ingredient == null) {
                    throw new EntityNotFoundException("Malzeme bilgisi alınamadı: " + req.ingredientName());
                }

                RecipeIngredient ri = RecipeIngredient.builder()
                        .recipe(recipe)
                        .ingredient(ingredient)
                        .amount(req.amount())
                        .unit(unit)
                        .build();
                recipe.getRecipeIngredients().add(ri);

                double factor = calculate100gFactor(req.amount(), unit, ingredient);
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

    private double calculate100gFactor(double amount, String unit, Ingredient ingredient) {
        if (amount <= 0) {
            return 0.0;
        }
        String u = (unit == null ? "gram" : unit).trim().toLowerCase(TR_LOCALE);
        String name = (ingredient != null && ingredient.getName() != null)
                ? ingredient.getName().trim().toLowerCase(TR_LOCALE)
                : "";

        double grams = switch (u) {
            case "kg", "kilogram", "kılogram" -> amount * 1000.0;
            case "g", "gr", "gram" -> amount;
            case "litre", "lıtre", "lt", "l" -> amount * 1000.0 * getLiquidDensity(name);
            case "ml", "mililitre", "mılılıtre" -> amount * getLiquidDensity(name);
            case "su bardağı", "sb", "bardak" -> amount * getCupGrams(name);
            case "çay bardağı", "çb" -> amount * (getCupGrams(name) * 0.5);
            case "fincan", "kahve fincanı" -> amount * (getCupGrams(name) * 0.35);
            case "yemek kaşığı", "yk" -> amount * getTablespoonGrams(name);
            case "tatlı kaşığı", "tk" -> amount * (getTablespoonGrams(name) * 0.6);
            case "çay kaşığı", "çk" -> amount * (getTablespoonGrams(name) * 0.33);
            case "adet", "tane" -> amount * getPieceGrams(name);
            case "diş" -> amount * 5.0;
            case "dilim" -> amount * getSliceGrams(name);
            case "demet" -> amount * 50.0;
            case "yaprak" -> amount * 5.0;
            case "tutam" -> amount * 1.0;
            case "paket" -> amount * getPackageGrams(name);
            default -> amount;
        };
        return grams / 100.0;
    }

    private double getLiquidDensity(String name) {
        if (containsAny(name, "yağ", "zeytinyağı", "ayçiçek", "mısırözü", "oil")) return 0.92;
        if (containsAny(name, "bal", "pekmez", "honey", "molasses", "şurup")) return 1.40;
        if (containsAny(name, "süt", "milk", "krema", "cream", "ayran", "kefir")) return 1.03;
        if (containsAny(name, "yoğurt", "yogurt")) return 1.05;
        return 1.0;
    }

    private double getCupGrams(String name) {
        // Standart 200 ml su bardağı bazlı yoğunluk ağırlıkları
        if (containsAny(name, "un", "nişasta", "kakao", "pudra", "flour", "starch", "cocoa")) return 115.0;
        if (containsAny(name, "yulaf", "oat")) return 90.0;
        if (containsAny(name, "şeker", "sugar")) return 175.0;
        if (containsAny(name, "pirinç", "bulgur", "mercimek", "nohut", "fasulye", "kinoa", "rice", "lentil")) return 175.0;
        if (containsAny(name, "yağ", "zeytinyağı", "sıvı yağ", "oil")) return 184.0;
        if (containsAny(name, "tereyağı", "margarin", "butter")) return 190.0;
        if (containsAny(name, "bal", "pekmez", "reçel", "tahin", "salça", "honey")) return 280.0;
        if (containsAny(name, "ceviz", "fındık", "badem", "fıstık", "kaşar", "peynir", "cheese", "nut")) return 105.0;
        if (containsAny(name, "yoğurt", "yogurt")) return 210.0;
        if (containsAny(name, "süt", "milk", "krema")) return 206.0;
        return 200.0;
    }

    private double getTablespoonGrams(String name) {
        // Standart 15 ml yemek kaşığı bazlı ağırlıklar
        if (containsAny(name, "un", "nişasta", "kakao", "pudra", "flour", "cocoa")) return 9.0;
        if (containsAny(name, "baharat", "tarçın", "kimyon", "karabiber", "pul biber", "kekik", "nane")) return 7.0;
        if (containsAny(name, "şeker", "tuz", "sugar", "salt", "pirinç", "bulgur")) return 15.0;
        if (containsAny(name, "yağ", "zeytinyağı", "oil")) return 13.8;
        if (containsAny(name, "tereyağı", "margarin", "butter", "yoğurt", "krema")) return 15.0;
        if (containsAny(name, "bal", "pekmez", "salça", "tahin", "reçel", "paste", "honey")) return 21.0;
        return 15.0;
    }

    private double getPieceGrams(String name) {
        if (containsAny(name, "yumurta", "egg")) return 60.0;
        if (containsAny(name, "domates", "soğan", "patates", "elma", "portakal", "armut", "tomato", "onion", "potato", "apple")) return 120.0;
        if (containsAny(name, "havuç", "salatalık", "muz", "kabak", "patlıcan", "carrot", "cucumber", "banana")) return 100.0;
        if (containsAny(name, "limon", "lemon")) return 80.0;
        if (containsAny(name, "biber", "pepper")) return 55.0;
        if (containsAny(name, "sarımsak", "garlic")) return 40.0;
        if (containsAny(name, "ceviz", "walnut")) return 5.0;
        if (containsAny(name, "badem", "fındık", "zeytin", "almond", "hazelnut", "olive")) return 3.0;
        if (containsAny(name, "tavuk göğsü", "biftek", "fileto", "chicken breast", "steak")) return 180.0;
        return 60.0;
    }

    private double getSliceGrams(String name) {
        if (containsAny(name, "ekmek", "bread")) return 30.0;
        if (containsAny(name, "peynir", "kaşar", "sucuk", "salam", "cheese")) return 20.0;
        return 25.0;
    }

    private double getPackageGrams(String name) {
        if (containsAny(name, "kabartma tozu", "vanilya", "vanilin", "maya", "baking powder", "yeast")) return 10.0;
        if (containsAny(name, "krema", "cream")) return 200.0;
        if (containsAny(name, "tereyağı", "margarin", "butter")) return 250.0;
        if (containsAny(name, "makarna", "spagetti", "pasta")) return 500.0;
        return 100.0;
    }

    private boolean containsAny(String source, String... keywords) {
        for (String keyword : keywords) {
            if (source.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public RecipeResponse toResponse(Recipe recipe) {
        List<RecipeIngredientResponse> ingredientResponses = recipe.getRecipeIngredients() == null
                ? List.of()
                : recipe.getRecipeIngredients().stream()
                .map(ri -> {
                    double factor = calculate100gFactor(ri.getAmount(), ri.getUnit(), ri.getIngredient());
                    double estCal = round(safe(ri.getIngredient() != null ? ri.getIngredient().getCaloriesPer100g() : null) * factor);
                    return new RecipeIngredientResponse(
                            ri.getId(),
                            ri.getIngredient() != null ? ri.getIngredient().getId() : null,
                            ri.getIngredient() != null ? ri.getIngredient().getName() : "",
                            ri.getAmount(),
                            ri.getUnit(),
                            estCal
                    );
                })
                .toList();

        List<Review> reviews = recipe.getReviews() == null ? List.of() : recipe.getReviews();
        double avgRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        int favoriteCount = recipe.getFavorites() == null ? 0 : recipe.getFavorites().size();

        return new RecipeResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstructions(),
                recipe.getPrepTimeMinutes(),
                recipe.getServings(),
                recipe.getImageUrl(),
                recipe.getCategory() != null ? recipe.getCategory().getId() : null,
                recipe.getCategory() != null ? recipe.getCategory().getName() : null,
                recipe.getUser() != null ? recipe.getUser().getUsername() : null,
                recipe.getTotalCalories(),
                recipe.getTotalProtein(),
                recipe.getTotalCarbs(),
                recipe.getTotalFat(),
                round(avgRating),
                reviews.size(),
                favoriteCount,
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