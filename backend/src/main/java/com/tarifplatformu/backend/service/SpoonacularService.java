package com.tarifplatformu.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.tarifplatformu.backend.entity.Ingredient;
import com.tarifplatformu.backend.repository.IngredientRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Comparator;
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
            // Temel malzemeler & unlu mamuller
            Map.entry("un", "flour"),
            Map.entry("buğday unu", "wheat flour"),
            Map.entry("tam buğday unu", "whole wheat flour"),
            Map.entry("mısır unu", "cornmeal"),
            Map.entry("galeta unu", "breadcrumbs"),
            Map.entry("nişasta", "cornstarch"),
            Map.entry("kabartma tozu", "baking powder"),
            Map.entry("karbonat", "baking soda"),
            Map.entry("maya", "yeast"),
            Map.entry("şeker", "sugar"),
            Map.entry("toz şeker", "white sugar"),
            Map.entry("esmer şeker", "brown sugar"),
            Map.entry("pudra şekeri", "powdered sugar"),
            Map.entry("bal", "honey"),
            Map.entry("pekmez", "molasses"),
            // Çikolata, tatlı, kahve, şurup
            Map.entry("bitter çikolata", "dark chocolate"),
            Map.entry("sütlü çikolata", "milk chocolate"),
            Map.entry("beyaz çikolata", "white chocolate"),
            Map.entry("çikolata", "chocolate"),
            Map.entry("kakao", "cocoa powder"),
            Map.entry("şekerli vanilin", "vanilla sugar"),
            Map.entry("vanilin", "vanilla extract"),
            Map.entry("vanilya", "vanilla extract"),
            Map.entry("granül kahve", "instant coffee"),
            Map.entry("kahve", "coffee"),
            Map.entry("gül suyu", "rose water"),
            Map.entry("meyve şurubu", "simple syrup"),
            Map.entry("şurup", "simple syrup"),
            Map.entry("nar ekşisi", "pomegranate molasses"),
            // Yağlar, soslar & süt ürünleri
            Map.entry("tereyağ", "butter"),
            Map.entry("tereyağı", "butter"),
            Map.entry("margarin", "margarine"),
            Map.entry("zeytinyağ", "olive oil"),
            Map.entry("zeytinyağı", "olive oil"),
            Map.entry("zeytin yağı", "olive oil"),
            Map.entry("sıvı yağ", "vegetable oil"),
            Map.entry("ayçiçek yağı", "sunflower oil"),
            Map.entry("sirke", "vinegar"),
            Map.entry("elma sirkesi", "apple cider vinegar"),
            Map.entry("üzüm sirkesi", "white wine vinegar"),
            Map.entry("balzamik sirke", "balsamic vinegar"),
            Map.entry("limon suyu", "lemon juice"),
            Map.entry("soya sosu", "soy sauce"),
            Map.entry("ketçap", "ketchup"),
            Map.entry("mayonez", "mayonnaise"),
            Map.entry("hardal", "mustard"),
            Map.entry("pesto sos", "pesto"),
            Map.entry("pesto", "pesto"),
            Map.entry("sıvı krema", "heavy cream"),
            Map.entry("krema", "heavy cream"),
            Map.entry("süt", "milk"),
            Map.entry("yoğurt", "yogurt"),
            Map.entry("süzme yoğurt", "greek yogurt"),
            Map.entry("labne", "cream cheese"),
            Map.entry("peynir", "cheese"),
            Map.entry("beyaz peynir", "feta cheese"),
            Map.entry("lor peyniri", "ricotta cheese"),
            Map.entry("kaşar peyniri", "cheddar cheese"),
            Map.entry("mozzarella", "mozzarella cheese"),
            Map.entry("parmesan", "parmesan cheese"),
            Map.entry("yumurta", "egg"),
            // Et, tavuk, deniz ürünleri, bakliyat, tahıl
            Map.entry("tavuk göğsü", "chicken breast"),
            Map.entry("tavuk but", "chicken thigh"),
            Map.entry("tavuk", "chicken breast"),
            Map.entry("hindi", "turkey"),
            Map.entry("et", "beef"),
            Map.entry("dana eti", "beef"),
            Map.entry("kuzu eti", "lamb"),
            Map.entry("kıyma", "ground beef"),
            Map.entry("balık", "salmon"),
            Map.entry("somon", "salmon"),
            Map.entry("ton balığı", "tuna"),
            Map.entry("karides", "shrimp"),
            Map.entry("kırmızı mercimek", "red lentils"),
            Map.entry("yeşil mercimek", "green lentils"),
            Map.entry("mercimek", "lentils"),
            Map.entry("basmati pirinç", "basmati rice"),
            Map.entry("pirinç", "rice"),
            Map.entry("bulgur", "bulgur"),
            Map.entry("yulaf", "oats"),
            Map.entry("yulaf ezmesi", "rolled oats"),
            Map.entry("makarna", "pasta"),
            Map.entry("erişte", "noodles"),
            Map.entry("nohut", "chickpeas"),
            Map.entry("kuru fasulye", "white beans"),
            Map.entry("barbunya", "pinto beans"),
            Map.entry("bezelye", "peas"),
            Map.entry("mısır", "corn"),
            Map.entry("ekmek", "bread"),
            // Sebze, yeşillik & meyve
            Map.entry("domates", "tomato"),
            Map.entry("çeri domates", "cherry tomato"),
            Map.entry("domates salçası", "tomato paste"),
            Map.entry("biber salçası", "pepper paste"),
            Map.entry("salça", "tomato paste"),
            Map.entry("soğan", "onion"),
            Map.entry("kuru soğan", "onion"),
            Map.entry("mor soğan", "red onion"),
            Map.entry("taze soğan", "green onion"),
            Map.entry("sarımsak", "garlic"),
            Map.entry("toz kırmızı biber", "paprika"),
            Map.entry("kırmızı biber", "paprika"),
            Map.entry("pul biber", "red pepper flakes"),
            Map.entry("biber", "bell pepper"),
            Map.entry("yeşil biber", "green bell pepper"),
            Map.entry("kapya biber", "red bell pepper"),
            Map.entry("patates", "potato"),
            Map.entry("tatlı patates", "sweet potato"),
            Map.entry("salatalık", "cucumber"),
            Map.entry("havuç", "carrot"),
            Map.entry("ıspanak", "spinach"),
            Map.entry("roka", "arugula"),
            Map.entry("marul", "lettuce"),
            Map.entry("kıvırcık", "lettuce"),
            Map.entry("dere otu", "dill"),
            Map.entry("dereotu", "dill"),
            Map.entry("maydanoz", "parsley"),
            Map.entry("kişniş", "cilantro"),
            Map.entry("fesleğen", "basil"),
            Map.entry("lahana", "cabbage"),
            Map.entry("brokoli", "broccoli"),
            Map.entry("karnabahar", "cauliflower"),
            Map.entry("kabak", "zucchini"),
            Map.entry("patlıcan", "eggplant"),
            Map.entry("mantar", "mushroom"),
            Map.entry("avokado", "avocado"),
            Map.entry("zeytin", "olives"),
            Map.entry("limon", "lemon"),
            Map.entry("portakal", "orange"),
            Map.entry("mandalina", "tangerine"),
            Map.entry("armut", "pear"),
            Map.entry("armutlu", "pear"),
            Map.entry("nar", "pomegranate"),
            Map.entry("muz", "banana"),
            Map.entry("elma", "apple"),
            Map.entry("çilek", "strawberry"),
            Map.entry("kiraz", "cherry"),
            Map.entry("üzüm", "grapes"),
            Map.entry("karpuz", "watermelon"),
            Map.entry("kavun", "cantaloupe"),
            Map.entry("şeftali", "peach"),
            Map.entry("kayısı", "apricot"),
            Map.entry("erik", "plum"),
            Map.entry("kivi", "kiwi"),
            Map.entry("ananas", "pineapple"),
            // Kuruyemiş, baharat, su/buz
            Map.entry("ceviz", "walnuts"),
            Map.entry("fındık", "hazelnuts"),
            Map.entry("badem", "almonds"),
            Map.entry("fıstık", "peanuts"),
            Map.entry("antep fıstığı", "pistachios"),
            Map.entry("kaju", "cashews"),
            Map.entry("susam", "sesame seeds"),
            Map.entry("tahin", "tahini"),
            Map.entry("hindistan cevizi", "coconut"),
            Map.entry("tuz", "salt"),
            Map.entry("karabiber", "black pepper"),
            Map.entry("kimyon", "cumin"),
            Map.entry("zerdeçal", "turmeric"),
            Map.entry("köri", "curry powder"),
            Map.entry("nane", "dried mint"),
            Map.entry("taze nane", "fresh mint"),
            Map.entry("kekik", "oregano"),
            Map.entry("biberiye", "rosemary"),
            Map.entry("tarçın", "cinnamon"),
            Map.entry("muskat", "nutmeg"),
            Map.entry("zencefil", "ginger"),
            Map.entry("su", "water"),
            Map.entry("buz", "ice")
    );

    public SpoonacularService(
            IngredientRepository ingredientRepository,
            @Value("${spoonacular.api.base-url:https://api.spoonacular.com}") String baseUrl,
            @Value("${spoonacular.api.key:}") String apiKey) {
        this.ingredientRepository = ingredientRepository;
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public Ingredient getOrFetchIngredient(String rawName) {
        String cleanName = rawName.trim().toLowerCase(Locale.forLanguageTag("tr"));
        Optional<Ingredient> existingOpt = ingredientRepository.findByNameIgnoreCase(cleanName);

        if (existingOpt.isPresent()) {
            Ingredient existing = existingOpt.get();
            boolean missingNutrition = existing.getSpoonacularId() == null
                    && (existing.getCaloriesPer100g() == null || existing.getCaloriesPer100g() == 0.0)
                    && !"su".equals(cleanName)
                    && !"buz".equals(cleanName)
                    && !"tuz".equals(cleanName);
            if (!missingNutrition) {
                return existing;
            }
            Ingredient updated = fetchFromSpoonacular(cleanName, translateToEnglish(cleanName));
            if (updated.getSpoonacularId() != null) {
                existing.setSpoonacularId(updated.getSpoonacularId());
                existing.setCaloriesPer100g(updated.getCaloriesPer100g());
                existing.setProteinPer100g(updated.getProteinPer100g());
                existing.setCarbsPer100g(updated.getCarbsPer100g());
                existing.setFatPer100g(updated.getFatPer100g());
                return ingredientRepository.save(existing);
            }
            return existing;
        }

        Ingredient fetched = fetchFromSpoonacular(cleanName, translateToEnglish(cleanName));
        return ingredientRepository.save(fetched);
    }

    private String translateToEnglish(String cleanName) {
        if (TR_TO_EN.containsKey(cleanName)) {
            return TR_TO_EN.get(cleanName);
        }
        String padded = " " + cleanName + " ";
        return TR_TO_EN.entrySet().stream()
                .filter(e -> {
                    String key = e.getKey();
                    if (key.length() <= 3) {
                        return padded.contains(" " + key + " ");
                    }
                    return padded.contains(" " + key);
                })
                .max(Comparator.comparingInt(e -> e.getKey().length()))
                .map(Map.Entry::getValue)
                .orElse(cleanName);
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