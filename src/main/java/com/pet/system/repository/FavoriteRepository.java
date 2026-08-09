package com.pet.system.repository;

import com.pet.system.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserId(Long userId);
    Optional<Favorite> findByUserIdAndAnimalId(Long userId, Long animalId);
    boolean existsByUserIdAndAnimalId(Long userId, Long animalId);
    void deleteByUserIdAndAnimalId(Long userId, Long animalId);
}
