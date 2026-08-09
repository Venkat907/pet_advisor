package com.pet.system.controller;

import com.pet.system.model.*;
import com.pet.system.repository.*;
import com.pet.system.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;
    private final RecommendationRepository recommendationRepository;

    public AdminController(AdminService adminService, AnimalRepository animalRepository, 
                           UserRepository userRepository, FeedbackRepository feedbackRepository,
                           RecommendationRepository recommendationRepository) {
        this.adminService = adminService;
        this.animalRepository = animalRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.recommendationRepository = recommendationRepository;
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics() {
        try {
            Map<String, Object> analytics = adminService.getDashboardAnalytics();
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error compiling analytics: " + e.getMessage()));
        }
    }

    // --- Animal CRUD ---
    @PostMapping("/animals")
    public ResponseEntity<?> createAnimal(@RequestBody Animal animal) {
        if (animal.getName() == null || animal.getCategory() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Animal name and category are required."));
        }
        Animal saved = animalRepository.save(animal);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/animals/{id}")
    public ResponseEntity<?> updateAnimal(@PathVariable Long id, @RequestBody Animal details) {
        return animalRepository.findById(id)
                .map(animal -> {
                    animal.setName(details.getName());
                    animal.setScientificName(details.getScientificName());
                    animal.setCategory(details.getCategory());
                    animal.setBreed(details.getBreed());
                    animal.setImageUrl(details.getImageUrl());
                    animal.setHabitat(details.getHabitat());
                    animal.setNativeRegion(details.getNativeRegion());
                    animal.setLifespan(details.getLifespan());
                    animal.setFood(details.getFood());
                    animal.setWaterRequirement(details.getWaterRequirement());
                    animal.setExerciseLevel(details.getExerciseLevel());
                    animal.setGroomingLevel(details.getGroomingLevel());
                    animal.setShelterRequirement(details.getShelterRequirement());
                    if (details.getMaintenanceCost() != null) animal.setMaintenanceCost(details.getMaintenanceCost());
                    animal.setTempMin(details.getTempMin());
                    animal.setTempMax(details.getTempMax());
                    animal.setHumidityMin(details.getHumidityMin());
                    animal.setHumidityMax(details.getHumidityMax());
                    animal.setRainfallMin(details.getRainfallMin());
                    animal.setRainfallMax(details.getRainfallMax());
                    animal.setAltitudeMin(details.getAltitudeMin());
                    animal.setAltitudeMax(details.getAltitudeMax());
                    return ResponseEntity.ok(animalRepository.save(animal));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/animals/{id}")
    public ResponseEntity<?> deleteAnimal(@PathVariable Long id) {
        if (animalRepository.existsById(id)) {
            animalRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Animal deleted successfully."));
        }
        return ResponseEntity.notFound().build();
    }




    // --- User Management ---
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "User account deleted successfully."));
        }
        return ResponseEntity.notFound().build();
    }

    // --- Feedback and Recommendations logs ---
    @GetMapping("/feedbacks")
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        return ResponseEntity.ok(feedbackRepository.findAll());
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Recommendation>> getAllRecommendations() {
        return ResponseEntity.ok(recommendationRepository.findAll());
    }
}
