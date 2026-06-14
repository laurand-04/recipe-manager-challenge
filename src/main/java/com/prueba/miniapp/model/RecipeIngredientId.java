package com.prueba.miniapp.model;

import java.io.Serializable;

public class RecipeIngredientId implements Serializable {

    @SuppressWarnings("unused")
    private Long recipe;
    @SuppressWarnings("unused")
    private Long ingredient;

    public RecipeIngredientId() {
    }

    public RecipeIngredientId(Long recipe, Long ingredient) {
        this.recipe = recipe;
        this.ingredient = ingredient;
    }
}
