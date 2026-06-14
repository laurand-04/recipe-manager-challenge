package com.prueba.miniapp.service;

import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeFileReaderService {

    public List<String> readRecipes(String fileName) {
        List<String> recipes = new ArrayList<>();
        try (InputStream inputStream = getClass().getResourceAsStream(fileName)) {
            if (inputStream != null) {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                    recipes = reader.lines().filter(line -> !line.trim().isEmpty())
                            .collect(Collectors.toList());
                }
            } else {
                System.err.println("File " + fileName + " not found in classpath.");
            }
        } catch (Exception e) {
            System.err.println("Error reading " + fileName + ": " + e.getMessage());
        }
        return recipes;
    }
}
