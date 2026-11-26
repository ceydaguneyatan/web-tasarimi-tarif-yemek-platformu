package com.tarifplatformu.backend.controller;

import com.tarifplatformu.backend.dto.IngredientDto;
import com.tarifplatformu.backend.entity.Ingredient;
import com.tarifplatformu.backend.repository.IngredientRepository;
import com.tarifplatformu.backend.service.SpoonacularService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientRepository ingredientRepository;
    private final SpoonacularService spoonacularService;

    @GetMapping
    public List<IngredientDto> getAllCached() {
        return ingredientRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/lookup")
    public IngredientDto lookupIngredient(@RequestParam String query) {
        Ingredient ingredient = spoonacularService.getOrFetchIngredient(query);
        return toDto(ingredient);
    }

    private IngredientDto toDto(Ingredient i) {
        return new IngredientDto(
                i.getId(), i.getName(), i.getSpoonacularId(),
                i.getCaloriesPer100g(), i.getProteinPer100g(), i.getCarbsPer100g(), i.getFatPer100g()
        );
    }
}
