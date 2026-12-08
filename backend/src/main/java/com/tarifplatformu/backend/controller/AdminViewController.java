package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.entity.Category;
import com.tarifplatformu.backend.repository.CategoryRepository;
import com.tarifplatformu.backend.repository.RecipeRepository;
import com.tarifplatformu.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminViewController {

    private final CategoryRepository categoryRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @GetMapping
    public String adminDashboard(Model model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("recipes", recipeRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("frontendUrl", frontendUrl);
        return "admin";
    }

    @PostMapping("/categories")
    public String addCategory(@RequestParam String name,
                              @RequestParam(required = false) String description,
                              RedirectAttributes redirectAttributes) {
        if (name == null || name.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kategori adı boş olamaz.");
            return "redirect:/admin";
        }
        if (categoryRepository.existsByNameIgnoreCase(name.trim())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bu kategori zaten mevcut.");
            return "redirect:/admin";
        }
        categoryRepository.save(Category.builder()
                .name(name.trim())
                .description(description)
                .build());
        redirectAttributes.addFlashAttribute("successMessage", "Kategori eklendi.");
        return "redirect:/admin";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Kategori silindi.");
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Bu kategoriye bağlı tarifler olduğu için silinemez.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/recipes/{id}/delete")
    public String deleteRecipe(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        recipeRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tarif sistemden kaldırıldı.");
        return "redirect:/admin";
    }
}