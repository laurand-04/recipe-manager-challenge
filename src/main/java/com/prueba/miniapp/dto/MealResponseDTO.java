package com.prueba.miniapp.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonAutoDetect;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY)
public class MealResponseDTO {
    private List<MealDTO> meals;

    public List<MealDTO> getMeals() {
        return meals;
    }
}
