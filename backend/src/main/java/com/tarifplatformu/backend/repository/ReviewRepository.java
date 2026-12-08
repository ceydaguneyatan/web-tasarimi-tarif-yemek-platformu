package com.tarifplatformu.backend.repository;

import com.tarifplatformu.backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRecipeIdOrderByCreatedAtDesc(Long recipeId);
    long countByUserId(Long userId);
    List<Review> findAllByOrderByCreatedAtDesc();
}