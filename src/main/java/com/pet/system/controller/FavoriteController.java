package com.pet.system.controller;

import com.pet.system.model.Animal;
import com.pet.system.model.User;
import com.pet.system.repository.UserRepository;
import com.pet.system.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final UserService userService;
    private final UserRepository userRepository;

    public FavoriteController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not authenticated"));
    }

    @GetMapping
    public ResponseEntity<?> getFavorites() {
        try {
            User user = getAuthenticatedUser();
            List<Animal> favorites = userService.getFavorites(user.getId());
            return ResponseEntity.ok(favorites);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{animalId}")
    public ResponseEntity<?> addFavorite(@PathVariable Long animalId) {
        try {
            User user = getAuthenticatedUser();
            userService.addFavorite(user.getId(), animalId);
            return ResponseEntity.ok(Map.of("message", "Animal added to favorites."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{animalId}")
    public ResponseEntity<?> removeFavorite(@PathVariable Long animalId) {
        try {
            User user = getAuthenticatedUser();
            userService.removeFavorite(user.getId(), animalId);
            return ResponseEntity.ok(Map.of("message", "Animal removed from favorites."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/{animalId}/check")
    public ResponseEntity<?> checkFavorite(@PathVariable Long animalId) {
        try {
            User user = getAuthenticatedUser();
            boolean isFav = userService.isFavorite(user.getId(), animalId);
            return ResponseEntity.ok(Map.of("isFavorite", isFav));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("isFavorite", false));
        }
    }
}
