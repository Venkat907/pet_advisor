package com.pet.system.repository;

import com.pet.system.model.Disease;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiseaseRepository extends JpaRepository<Disease, Long> {
    List<Disease> findByAnimalId(Long animalId);
}
