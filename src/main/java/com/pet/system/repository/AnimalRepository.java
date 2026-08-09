package com.pet.system.repository;

import com.pet.system.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    List<Animal> findByCategoryIgnoreCase(String category);
    
    @Query("SELECT a FROM Animal a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.breed) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(a.category) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Animal> searchAnimals(@Param("query") String query);
}
