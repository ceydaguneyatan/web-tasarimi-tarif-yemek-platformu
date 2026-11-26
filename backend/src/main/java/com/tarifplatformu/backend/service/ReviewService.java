package com.tarifplatformu.backend.service;

import com.tarifplatformu.backend.dto.ReviewRequest;
import com.tarifplatformu.backend.dto.ReviewResponse;
import com.tarifplatformu.backend.entity.Recipe;
import com.tarifplatformu.backend.entity.Review;
import com.tarifplatformu.backend.entity.Role;
import com.tarifplatformu.backend.entity.User;
import com.tarifplatformu.backend.repository.RecipeRepository;
import com.tarifplatformu.backend.repository.ReviewRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRecipe(Long recipeId) {
        return reviewRepository.findByRecipeIdOrderByCreatedAtDesc(recipeId).stream()
                .map(r -> new ReviewResponse(r.getId(), r.getUser().getUsername(), r.getRating(), r.getComment(), r.getCreatedAt()))
                .toList();
    }

    @Transactional
    public ReviewResponse addReview(Long recipeId, ReviewRequest request, String username) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new EntityNotFoundException("Tarif bulunamadı: " + recipeId));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));

        Review saved = reviewRepository.save(Review.builder()
                .recipe(recipe)
                .user(user)
                .rating(request.rating())
                .comment(request.comment().trim())
                .build());

        return new ReviewResponse(saved.getId(), user.getUsername(), saved.getRating(), saved.getComment(), saved.getCreatedAt());
    }

    @Transactional
    public void deleteReview(Long reviewId, String username) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new EntityNotFoundException("Yorum bulunamadı: " + reviewId));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Kullanıcı bulunamadı: " + username));

        if (!review.getUser().getId().equals(user.getId()) && user.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bu yorumu silme yetkiniz yok.");
        }
        reviewRepository.delete(review);
    }
}
