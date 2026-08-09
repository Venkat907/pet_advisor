package com.pet.system.service;

import com.pet.system.model.*;
import com.pet.system.repository.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AnimalRepository animalRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final RecommendationRepository recommendationRepository;
    private final WeatherHistoryRepository weatherHistoryRepository;
    private final FeedbackRepository feedbackRepository;

    public AdminService(UserRepository userRepository, AnimalRepository animalRepository, 
                        SearchHistoryRepository searchHistoryRepository, RecommendationRepository recommendationRepository,
                        WeatherHistoryRepository weatherHistoryRepository, FeedbackRepository feedbackRepository) {
        this.userRepository = userRepository;
        this.animalRepository = animalRepository;
        this.searchHistoryRepository = searchHistoryRepository;
        this.recommendationRepository = recommendationRepository;
        this.weatherHistoryRepository = weatherHistoryRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public Map<String, Object> getDashboardAnalytics() {
        Map<String, Object> stats = new HashMap<>();

        // Registered Users Count
        stats.put("totalUsers", userRepository.count());
        
        // Total Animals Count
        stats.put("totalAnimals", animalRepository.count());

        // Total Searches Count
        stats.put("totalSearches", searchHistoryRepository.count());

        // Total Recommendations calculated
        stats.put("totalRecommendations", recommendationRepository.count());

        // Recent searches
        stats.put("recentSearches", searchHistoryRepository.findTop10ByOrderByTimestampDesc());

        // Recent Climate queries
        stats.put("recentClimateQueries", weatherHistoryRepository.findTop10ByOrderByTimestampDesc());

        // Feedback messages
        stats.put("feedbacks", feedbackRepository.findAll());

        // Recommendation distribution (Most recommended categories)
        List<Recommendation> recommendations = recommendationRepository.findAll();
        Map<String, Integer> scoreDist = new HashMap<>();
        Map<Long, Integer> animalRecCount = new HashMap<>();
        
        for (Recommendation r : recommendations) {
            scoreDist.put(r.getMatchCategory(), scoreDist.getOrDefault(r.getMatchCategory(), 0) + 1);
            animalRecCount.put(r.getAnimalId(), animalRecCount.getOrDefault(r.getAnimalId(), 0) + 1);
        }
        stats.put("matchCategoryDistribution", scoreDist);

        // Map Animal ID counts to Animal names for dashboard rendering
        List<Map<String, Object>> topAnimals = new ArrayList<>();
        animalRecCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(entry -> {
                    Optional<Animal> animalOpt = animalRepository.findById(entry.getKey());
                    if (animalOpt.isPresent()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("name", animalOpt.get().getName());
                        item.put("count", entry.getValue());
                        topAnimals.add(item);
                    }
                });
        stats.put("topRecommendedAnimals", topAnimals);

        return stats;
    }
}
