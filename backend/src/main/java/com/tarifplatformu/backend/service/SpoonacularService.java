package com.tarifplatformu.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.tarifplatformu.backend.entity.Ingredient;
import com.tarifplatformu.backend.repository.IngredientRepository;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class SpoonacularService {

    private final IngredientRepository ingredientRepository;
    private final RestClient restClient;
    private final String apiKey;

    private static final Map<String, String> TR_TO_EN = Map.ofEntries(
            Map.entry("domates", "tomato"),
            Map.entry("yumurta", "egg"),
            Map.entry("süt", "milk"),
            Map.entry("un", "flour"),
            Map.entry("şeker", "sugar"),
            Map.entry("tereyağı", "butter"),
            Map.entry("zeytinyağı", "olive oil"),
            Map.entry("tavuk", "chicken breast"),
            Map.entry("et", "beef"),
            Map.entry("kıyma", "ground beef"),
            Map.entry("soğan", "onion"),
            Map.entry("sarımsak", "garlic"),
            Map.entry("biber", "bell pepper"),
            Map.entry("patates", "potato"),
            Map.entry("pirinç", "rice"),
            Map.entry("makarna", "pasta"),
            Map.entry("peynir", "cheese"),
            Map.entry("yoğurt", "yogurt"),
            Map.entry("ekmek", "bread"),
            Map.entry("salatalık", "cucumber"),
            Map.entry("havuç", "carrot"),
            Map.entry("limon", "lemon"),
            Map.entry("muz", "banana"),
            Map.entry("elma", "apple"),
            Map.entry("mercimek", "lentils")
    );

    public SpoonacularService(
            IngredientRepository ingredientRepository,
            @Value("${spoonacular.api.base-url:https://api.spoonacular.com}") String baseUrl,
            @Value("${spoonacular.api.key}") String apiKey) {
        this.ingredientRepository = ingredientRepository;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public Ingredient getOrFetchIngredient(String rawName) {
        String cleanName = rawName.trim().toLowerCase(Locale.forLanguageTag("tr"));
        Optional<Ingredient> existing = ingredientRepository.findByNameIgnoreCase(cleanName);
        if (existing.isPresent()) {
            return existing.get();
        }
        String queryName = TR_TO_EN.getOrDefault(cleanName, cleanName);
        Ingredient fetched = fetchFromSpoonacular(cleanName, queryName);
        return ingredientRepository.save(fetched);
    }

    private Ingredient fetchFromSpoonacular(String originalName, String englishQuery) {
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("BURAYA")) {
            log.warn("Spoonacular API key tanımlı değil, '{}' için 0 değerleri kaydediliyor.", originalName);
            return defaultIngredient(originalName);
        }

        try {
            JsonNode searchResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/food/ingredients/search")
                            .queryParam("query", englishQuery)
                            .queryParam("number", 1)
                            .queryParam("apiKey", apiKey)
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (searchResponse == null || !searchResponse.has("results") || searchResponse.get("results").isEmpty()) {
                log.warn("Spoonacular'da malzeme bulunamadı: {}", englishQuery);
                return defaultIngredient(originalName);
            }

            long spoonacularId = searchResponse.get("results").get(0).get("id").asLong();

            JsonNode infoResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/food/ingredients/{id}/information")
                            .queryParam("amount", 100)
                            .queryParam("unit", "grams")
                            .queryParam("apiKey", apiKey)
                            .build(spoonacularId))
                    .retrieve()
                    .body(JsonNode.class);

            double calories = 0.0, protein = 0.0, carbs = 0.0, fat = 0.0;
            if (infoResponse != null && infoResponse.has("nutrition") && infoResponse.get("nutrition").has("nutrients")) {
                for (JsonNode nutrient : infoResponse.get("nutrition").get("nutrients")) {
                    String nutrientName = nutrient.get("name").asText();
                    double amount = nutrient.get("amount").asDouble();
                    switch (nutrientName) {
                        case "Calories" -> calories = amount;
                        case "Protein" -> protein = amount;
                        case "Carbohydrates" -> carbs = amount;
                        case "Fat" -> fat = amount;
                    }
                }
            }

            return Ingredient.builder()
                    .name(originalName)
                    .spoonacularId(spoonacularId)
                    .caloriesPer100g(round(calories))
                    .proteinPer100g(round(protein))
                    .carbsPer100g(round(carbs))
                    .fatPer100g(round(fat))
                    .build();

        } catch (Exception ex) {
            log.error("Spoonacular API hatası ({}): {}", englishQuery, ex.getMessage());
            return defaultIngredient(originalName);
        }
    }

    private Ingredient defaultIngredient(String name) {
        return Ingredient.builder()
                .name(name)
                .caloriesPer100g(0.0)
                .proteinPer100g(0.0)
                .carbsPer100g(0.0)
                .fatPer100g(0.0)
                .build();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
