package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.dto.RecipeResponse;
import com.tarifplatformu.backend.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public List<RecipeResponse> getMyFavorites(Authentication authentication) {
        return favoriteService.getUserFavorites(authentication.getName());
    }

    @PostMapping("/{recipeId}")
    public Map<String, Boolean> toggleFavorite(@PathVariable Long recipeId, Authentication authentication) {
        boolean favorited = favoriteService.toggleFavorite(recipeId, authentication.getName());
        return Map.of("favorited", favorited);
    }
}
