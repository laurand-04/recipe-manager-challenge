package com.prueba.miniapp.client;

import com.prueba.miniapp.dto.MealResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MealDbClient {

    private final RestClient restClient;

    public MealDbClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://www.themealdb.com/api/json/v1/1")
                .build();
    }

    public MealResponseDTO fetchRecipeByName(String recipeName) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search.php")
                            .queryParam("s", recipeName)
                            .build())
                    .retrieve()
                    .body(MealResponseDTO.class);
                    
        } catch (Exception e) {
            System.err.println("Error de red al consultar la receta: " + recipeName);
            return null;
        }
    }
}
