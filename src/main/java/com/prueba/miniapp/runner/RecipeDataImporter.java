package com.prueba.miniapp.runner;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.prueba.miniapp.service.RecipeFileReaderService;
import com.prueba.miniapp.service.RecipeProcessingService;

@Component
public class RecipeDataImporter implements CommandLineRunner {

    private final RecipeFileReaderService fileReaderService;
    private final RecipeProcessingService recipeProcessingService;

    public RecipeDataImporter(RecipeFileReaderService fileReaderService,
            RecipeProcessingService recipeProcessingService) {
        this.fileReaderService = fileReaderService;
        this.recipeProcessingService = recipeProcessingService;
    }

    @Override
    public void run(String... args) throws Exception {
        List<String> recipeNames = fileReaderService.readRecipes("/recipes.txt");

        for (String name : recipeNames) {
            recipeProcessingService.processRecipe(name);
        }

        System.out.println("Recetas leídas: " + recipeNames.size());
        System.out.println("Encontradas: " + recipeProcessingService.getFoundCount());
        System.out.println("No encontradas: " + recipeProcessingService.getNotFoundCount());
        System.out.println("Guardadas: " + recipeProcessingService.getSavedCount());
    }
}
