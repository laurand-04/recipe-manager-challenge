package com.prueba.miniapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.prueba.miniapp.model.Recipe;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    Optional<Recipe> findByName(String name);
}
