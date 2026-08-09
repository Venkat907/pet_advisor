package com.pet.system.service;

import com.pet.system.model.Favorite;
import com.pet.system.model.User;
import com.pet.system.model.Animal;
import com.pet.system.repository.FavoriteRepository;
import com.pet.system.repository.UserRepository;
import com.pet.system.repository.AnimalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final AnimalRepository animalRepository;

    public UserService(UserRepository userRepository, FavoriteRepository favoriteRepository, AnimalRepository animalRepository) {
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.animalRepository = animalRepository;
    }

    @Transactional
    public User loginOrRegister(String email) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    // Seed the first user or special email as Admin for testing convenience!
                    String role = "ROLE_USER";
                    if ("admin@example.com".equals(email)) {
                        role = "ROLE_ADMIN";
                    }
                    // Generate a default name from the email
                    String defaultName = email.split("@")[0];
                    User newUser = new User(email, "User " + defaultName, role);
                    return userRepository.save(newUser);
                });
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateProfile(String email, String fullName, String preferredLocation) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setFullName(fullName);
        user.setPreferredLocation(preferredLocation);
        return userRepository.save(user);
    }

    @Transactional
    public void addFavorite(Long userId, Long animalId) {
        if (!favoriteRepository.existsByUserIdAndAnimalId(userId, animalId)) {
            Favorite favorite = new Favorite(userId, animalId);
            favoriteRepository.save(favorite);
        }
    }

    @Transactional
    public void removeFavorite(Long userId, Long animalId) {
        favoriteRepository.deleteByUserIdAndAnimalId(userId, animalId);
    }

    public List<Animal> getFavorites(Long userId) {
        List<Favorite> favorites = favoriteRepository.findByUserId(userId);
        List<Long> animalIds = favorites.stream()
                .map(Favorite::getAnimalId)
                .collect(Collectors.toList());
        return animalRepository.findAllById(animalIds);
    }

    public boolean isFavorite(Long userId, Long animalId) {
        return favoriteRepository.existsByUserIdAndAnimalId(userId, animalId);
    }
}
