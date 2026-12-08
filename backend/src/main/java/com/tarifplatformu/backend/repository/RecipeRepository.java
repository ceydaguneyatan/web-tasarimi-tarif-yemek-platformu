package com.tarifplatformu.backend.repository;

import com.tarifplatformu.backend.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Recipe> findByCategoryIdOrderByCreatedAtDesc(Long categoryId);
    List<Recipe> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);
    List<Recipe> findAllByOrderByCreatedAtDesc();
    List<Recipe> findByCategoryIdAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(Long categoryId, String title);
    long countByUserId(Long userId);
    long countByCategoryId(Long categoryId);
}