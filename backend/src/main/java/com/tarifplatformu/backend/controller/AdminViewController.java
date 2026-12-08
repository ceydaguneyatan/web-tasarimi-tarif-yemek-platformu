package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.entity.*;
import com.tarifplatformu.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminViewController {

    private final CategoryRepository categoryRepository;
    private final RecipeRepository recipeRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public record CategoryRow(Long id, String name, String description, long recipeCount) {}
    public record UserRow(Long id, String username, String email, Role role, LocalDateTime createdAt, long recipeCount, long reviewCount) {}
    public record RecipeRow(Long id, String title, String authorUsername, String categoryName, int reviewCount, double avgRating, LocalDateTime createdAt) {}
    public record ReviewRow(Long id, String username, String recipeTitle, Integer rating, String comment, LocalDateTime createdAt) {}

    @GetMapping
    @Transactional(readOnly = true)
    public String adminDashboard(@RequestParam(defaultValue = "categories") String tab, Model model) {
        List<CategoryRow> categories = categoryRepository.findAll().stream()
                .map(c -> new CategoryRow(c.getId(), c.getName(), c.getDescription(), recipeRepository.countByCategoryId(c.getId())))
                .toList();

        List<UserRow> users = userRepository.findAll().stream()
                .map(u -> new UserRow(
                        u.getId(),
                        u.getUsername(),
                        u.getEmail(),
                        u.getRole(),
                        u.getCreatedAt(),
                        recipeRepository.countByUserId(u.getId()),
                        reviewRepository.countByUserId(u.getId())
                ))
                .toList();

        List<RecipeRow> recipes = recipeRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(r -> {
                    double avg = r.getReviews().stream().mapToInt(Review::getRating).average().orElse(0.0);
                    return new RecipeRow(
                            r.getId(),
                            r.getTitle(),
                            r.getUser().getUsername(),
                            r.getCategory().getName(),
                            r.getReviews().size(),
                            Math.round(avg * 10.0) / 10.0,
                            r.getCreatedAt()
                    );
                })
                .toList();

        List<ReviewRow> reviews = reviewRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(rev -> new ReviewRow(
                        rev.getId(),
                        rev.getUser().getUsername(),
                        rev.getRecipe().getTitle(),
                        rev.getRating(),
                        rev.getComment(),
                        rev.getCreatedAt()
                ))
                .toList();

        model.addAttribute("categories", categories);
        model.addAttribute("users", users);
        model.addAttribute("recipes", recipes);
        model.addAttribute("reviews", reviews);
        model.addAttribute("activeTab", tab);
        model.addAttribute("frontendUrl", frontendUrl);
        return "admin";
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam String name,
                              @RequestParam(required = false) String description,
                              RedirectAttributes redirectAttributes) {
        if (name == null || name.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kategori adı boş bırakılamaz.");
            return "redirect:/admin?tab=categories";
        }
        if (categoryRepository.existsByNameIgnoreCase(name.trim())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bu kategori zaten mevcut.");
            return "redirect:/admin?tab=categories";
        }
        categoryRepository.save(Category.builder()
                .name(name.trim())
                .description(description)
                .build());
        redirectAttributes.addFlashAttribute("successMessage", "Kategori eklendi.");
        return "redirect:/admin?tab=categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Kategori silindi.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bu kategoriye bağlı tarifler olduğu için silinemez.");
        }
        return "redirect:/admin?tab=categories";
    }

    @PostMapping("/users/{id}/toggle-role")
    public String toggleUserRole(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        User target = userRepository.findById(id).orElse(null);
        if (target == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kullanıcı bulunamadı.");
            return "redirect:/admin?tab=users";
        }
        if (target.getUsername().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kendi yönetici rolünüzü değiştiremezsiniz.");
            return "redirect:/admin?tab=users";
        }
        target.setRole(target.getRole() == Role.ADMIN ? Role.USER : Role.ADMIN);
        userRepository.save(target);
        redirectAttributes.addFlashAttribute("successMessage", target.getUsername() + " kullanıcısının rolü güncellendi.");
        return "redirect:/admin?tab=users";
    }

    @PostMapping("/recipes/{id}/delete")
    public String deleteRecipe(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        recipeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tarif sistemden kaldırıldı.");
        return "redirect:/admin?tab=recipes";
    }

    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        reviewRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Yorum kaldırıldı.");
        return "redirect:/admin?tab=reviews";
    }
}