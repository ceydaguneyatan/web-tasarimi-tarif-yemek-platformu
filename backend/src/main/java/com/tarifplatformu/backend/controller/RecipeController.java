package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.dto.RecipeRequest;
import com.tarifplatformu.backend.dto.RecipeResponse;
import com.tarifplatformu.backend.dto.ReviewRequest;
import com.tarifplatformu.backend.dto.ReviewResponse;
import com.tarifplatformu.backend.service.RecipeService;
import com.tarifplatformu.backend.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;
    private final ReviewService reviewService;

    @GetMapping
    public List<RecipeResponse> listRecipes(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search) {
        return recipeService.getAllRecipes(categoryId, search);
    }

    @GetMapping("/{id}")
    public RecipeResponse getRecipe(@PathVariable Long id) {
        return recipeService.getRecipeById(id);
    }

    @PostMapping
    public ResponseEntity<RecipeResponse> createRecipe(
            @Valid @RequestBody RecipeRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recipeService.createRecipe(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    public RecipeResponse updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeRequest request,
            Authentication authentication) {
        return recipeService.updateRecipe(id, request, authentication.getName());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id, Authentication authentication) {
        recipeService.deleteRecipe(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> getReviews(@PathVariable Long id) {
        return reviewService.getReviewsByRecipe(id);
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(id, request, authentication.getName()));
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long reviewId, Authentication authentication) {
        reviewService.deleteReview(reviewId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
