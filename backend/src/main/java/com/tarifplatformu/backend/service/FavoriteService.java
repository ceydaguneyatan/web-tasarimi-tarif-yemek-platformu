package com.tarifplatformu.backend.service;

import com.tarifplatformu.backend.dto.RecipeResponse;
import com.tarifplatformu.backend.entity.Favorite;
import com.tarifplatformu.backend.entity.Recipe;
import com.tarifplatformu.backend.entity.User;
import com.tarifplatformu.backend.repository.FavoriteRepository;
import com.tarifplatformu.backend.repository.RecipeRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;
    private final RecipeService recipeService;

    @Transactional(readOnly = true)
    public List<RecipeResponse> getUserFavorites(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(fav -> recipeService.toResponse(fav.getRecipe()))
                .toList();
    }

    @Transactional
    public boolean toggleFavorite(Long recipeId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + recipeId));

        Optional<Favorite> existing = favoriteRepository.findByUserIdAndRecipeId(user.getId(), recipeId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return false; // favorilerden çıkarıldı
        } else {
            favoriteRepository.save(Favorite.builder().user(user).recipe(recipe).build());
            return true; // favorilere eklendi
        }
    }
}
