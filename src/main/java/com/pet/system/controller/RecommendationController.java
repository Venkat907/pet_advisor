package com.pet.system.controller;

import com.pet.system.model.*;
import com.pet.system.repository.AnimalRepository;
import com.pet.system.repository.RecommendationRepository;
import com.pet.system.repository.UserRepository;
import com.pet.system.service.ClimateSuitabilityEngine;
import com.pet.system.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final AnimalRepository animalRepository;
    private final WeatherService weatherService;
    private final ClimateSuitabilityEngine suitabilityEngine;
    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;

    public RecommendationController(AnimalRepository animalRepository, WeatherService weatherService, 
                                    ClimateSuitabilityEngine suitabilityEngine, RecommendationRepository recommendationRepository,
                                    UserRepository userRepository) {
        this.animalRepository = animalRepository;
        this.weatherService = weatherService;
        this.suitabilityEngine = suitabilityEngine;
        this.recommendationRepository = recommendationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/calculate")
    public ResponseEntity<?> calculateSuitability(@RequestParam Long animalId, @RequestParam String location) {
        Optional<Animal> animalOpt = animalRepository.findById(animalId);
        if (animalOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Animal not found."));
        }

        try {
            Map<String, Object> weather = weatherService.getWeather(location);
            double temp     = ((Number) weather.get("temperature")).doubleValue();
            double humidity = ((Number) weather.get("humidity")).doubleValue();
            double rainfall = ((Number) weather.get("rainfall")).doubleValue();
            double altitude = ((Number) weather.get("altitude")).doubleValue();

            Animal animal = animalOpt.get();
            ClimateSuitabilityEngine.SuitabilityResult result =
                    suitabilityEngine.calculateSuitability(animal, temp, humidity, rainfall, altitude);

            Long userId = null;
            try {
                String email = SecurityContextHolder.getContext().getAuthentication().getName();
                if (email != null && !"anonymousUser".equals(email)) {
                    Optional<User> userOpt = userRepository.findByEmail(email);
                    if (userOpt.isPresent()) userId = userOpt.get().getId();
                }
            } catch (Exception ignored) {}

            String weatherSnapshot = String.format("Temp: %.1f°C, Humid: %.0f%%, Rain: %.0fmm, Alt: %.0fm",
                    temp, humidity, rainfall, altitude);
            Recommendation recommendation = new Recommendation(
                    userId, animal.getId(), weather.get("location").toString(),
                    (double) result.getScore(), result.getCategory(),
                    result.getExplanation(), weatherSnapshot);
            recommendationRepository.save(recommendation);

            Map<String, Object> response = new HashMap<>();
            response.put("suitability", result);
            response.put("weather", weather);
            response.put("animal", animal);
            response.put("recommendationId", recommendation.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error: " + e.getMessage()));
        }
    }

    /**
     * Returns ALL animals ranked by climate suitability for the given location.
     * Optional minScore param (0–100, default 0) filters out animals below the threshold.
     * Optional category param filters by category (e.g. Pet, Livestock, Exotic, Poultry).
     */
    @GetMapping("/suitable")
    public ResponseEntity<?> getSuitableAnimals(
            @RequestParam String location,
            @RequestParam(defaultValue = "0") int minScore,
            @RequestParam(required = false) String category) {
        try {
            Map<String, Object> weather = weatherService.getWeather(location);
            double temp     = ((Number) weather.get("temperature")).doubleValue();
            double humidity = ((Number) weather.get("humidity")).doubleValue();
            double rainfall = ((Number) weather.get("rainfall")).doubleValue();
            double altitude = ((Number) weather.get("altitude")).doubleValue();

            List<Animal> animals = animalRepository.findAll();

            List<Map<String, Object>> results = new ArrayList<>();
            for (Animal animal : animals) {
                if (category != null && !category.isBlank()
                        && !animal.getCategory().equalsIgnoreCase(category)) continue;

                ClimateSuitabilityEngine.SuitabilityResult result =
                        suitabilityEngine.calculateSuitability(animal, temp, humidity, rainfall, altitude);

                if (result.getScore() >= minScore) {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("animal", animal);
                    entry.put("suitability", result);
                    results.add(entry);
                }
            }

            // Sort by score descending
            results.sort((a, b) -> {
                ClimateSuitabilityEngine.SuitabilityResult rA = (ClimateSuitabilityEngine.SuitabilityResult) a.get("suitability");
                ClimateSuitabilityEngine.SuitabilityResult rB = (ClimateSuitabilityEngine.SuitabilityResult) b.get("suitability");
                return Integer.compare(rB.getScore(), rA.getScore());
            });

            // Limit to top 30 animals per location request as requested by user
            if (results.size() > 30) {
                results = results.subList(0, 30);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("weather", weather);
            response.put("location", weather.get("location"));
            response.put("totalAnimals", animals.size());
            response.put("suitableCount", results.size());
            response.put("minScore", minScore);
            response.put("results", results);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error: " + e.getMessage()));
        }
    }
}

