package com.prueba.miniapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.prueba.miniapp.model.Ingredient;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    Optional<Ingredient> findByName(String name);
}
