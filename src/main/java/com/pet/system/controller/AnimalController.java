package com.pet.system.controller;

import com.pet.system.model.*;
import com.pet.system.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/animals")
public class AnimalController {

    private final AnimalRepository animalRepository;
    private final DiseaseRepository diseaseRepository;
    private final VaccinationRepository vaccinationRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final UserRepository userRepository;

    public AnimalController(AnimalRepository animalRepository, DiseaseRepository diseaseRepository, 
                            VaccinationRepository vaccinationRepository, SearchHistoryRepository searchHistoryRepository,
                            UserRepository userRepository) {
        this.animalRepository = animalRepository;
        this.diseaseRepository = diseaseRepository;
        this.vaccinationRepository = vaccinationRepository;
        this.searchHistoryRepository = searchHistoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Animal>> getAllAnimals() {
        return ResponseEntity.ok(animalRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAnimalDetails(@PathVariable Long id) {
        Optional<Animal> animalOpt = animalRepository.findById(id);
        if (animalOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Animal animal = animalOpt.get();
        List<Disease> diseases = diseaseRepository.findByAnimalId(id);
        List<Vaccination> vaccinations = vaccinationRepository.findByAnimalId(id);

        Map<String, Object> response = new HashMap<>();
        response.put("animal", animal);
        response.put("diseases", diseases);
        response.put("vaccinations", vaccinations);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchAnimals(@RequestParam String q) {
        List<Animal> results = animalRepository.searchAnimals(q);

        // Try to log search query
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            Long userId = null;
            if (email != null && !"anonymousUser".equals(email)) {
                Optional<User> userOpt = userRepository.findByEmail(email);
                if (userOpt.isPresent()) {
                    userId = userOpt.get().getId();
                }
            }
            SearchHistory history = new SearchHistory(userId, q);
            searchHistoryRepository.save(history);
        } catch (Exception e) {
            System.out.println("Could not save search history: " + e.getMessage());
        }

        return ResponseEntity.ok(results);
    }

    @GetMapping("/compare")
    public ResponseEntity<?> compareAnimals(@RequestParam String ids) {
        String[] idStrings = ids.split(",");
        List<Long> longIds = new ArrayList<>();
        for (String idStr : idStrings) {
            try {
                longIds.add(Long.parseLong(idStr.trim()));
            } catch (NumberFormatException e) {
                // ignore invalid numbers
            }
        }

        List<Animal> animals = animalRepository.findAllById(longIds);
        List<Map<String, Object>> comparisonList = new ArrayList<>();

        for (Animal a : animals) {
            Map<String, Object> data = new HashMap<>();
            data.put("animal", a);
            data.put("diseases", diseaseRepository.findByAnimalId(a.getId()));
            data.put("vaccinations", vaccinationRepository.findByAnimalId(a.getId()));
            comparisonList.add(data);
        }

        return ResponseEntity.ok(comparisonList);
    }
}
