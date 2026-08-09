package com.pet.system.repository;

import com.pet.system.model.ClimateData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClimateDataRepository extends JpaRepository<ClimateData, Long> {
    Optional<ClimateData> findByLocationIgnoreCase(String location);
}
