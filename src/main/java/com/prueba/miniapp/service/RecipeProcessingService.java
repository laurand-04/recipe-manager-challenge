package com.prueba.miniapp.service;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.prueba.miniapp.client.MealDbClient;
import com.prueba.miniapp.dto.MealDTO;
import com.prueba.miniapp.dto.MealResponseDTO;
import com.prueba.miniapp.model.Ingredient;
import com.prueba.miniapp.model.Recipe;
import com.prueba.miniapp.repository.IngredientRepository;
import com.prueba.miniapp.repository.RecipeRepository;

import jakarta.transaction.Transactional;

@Service
public class RecipeProcessingService {

    private final MealDbClient mealDbClient;
    private final RecipeRepository recipeRepository;
    private final IngredientRepository ingredientRepository;

    public RecipeProcessingService(MealDbClient mealDbClient, RecipeRepository recipeRepository,
            IngredientRepository ingredientRepository) {
        this.mealDbClient = mealDbClient;
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
    }

    private int foundCount = 0;
    private int notFoundCount = 0;
    private int savedCount = 0;

    @Transactional
    public void processRecipe(String name) {
        MealResponseDTO response = mealDbClient.fetchRecipeByName(name);

        if (response != null && response.getMeals() != null && !response.getMeals().isEmpty()) {
            foundCount++;
            for (MealDTO mealData : response.getMeals()) {
                Optional<Recipe> existingRecipe = recipeRepository.findByName(mealData.getStrMeal());
                if (existingRecipe.isEmpty()) {
                    Recipe recipe = new Recipe(mealData.getStrMeal(), mealData.getStrInstructions());

                    for (Map.Entry<String, String> entry : mealData.getIngredientMeasures().entrySet()) {
                        String ingName = entry.getKey();
                        String measure = entry.getValue();
                        Ingredient ingredient = ingredientRepository.findByName(ingName)
                                .orElseGet(() -> ingredientRepository.save(new Ingredient(ingName)));
                        recipe.addIngredient(ingredient, measure);
                    }

                    recipeRepository.save(recipe);
                    savedCount++;
                }
            }
        } else {
            notFoundCount++;
        }
    }

    public int getFoundCount() {
        return foundCount;
    }

    public int getNotFoundCount() {
        return notFoundCount;
    }

    public int getSavedCount() {
        return savedCount;
    }
}
