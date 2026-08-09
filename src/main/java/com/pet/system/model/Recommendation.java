package com.pet.system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
public class Recommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId; // Can be null if run by guest

    @Column(name = "animal_id", nullable = false)
    private Long animalId;

    @Column(nullable = false)
    private String location;

    @Column(name = "suitability_score")
    private Double suitabilityScore;

    @Column(name = "match_category")
    private String matchCategory; // Excellent Match, Good Match, Moderate Match, Not Recommended

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "weather_snapshot", columnDefinition = "TEXT")
    private String weatherSnapshot; // JSON or text summary of weather data

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Recommendation() {}

    public Recommendation(Long userId, Long animalId, String location, Double suitabilityScore, String matchCategory, String explanation, String weatherSnapshot) {
        this.userId = userId;
        this.animalId = animalId;
        this.location = location;
        this.suitabilityScore = suitabilityScore;
        this.matchCategory = matchCategory;
        this.explanation = explanation;
        this.weatherSnapshot = weatherSnapshot;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getAnimalId() { return animalId; }
    public void setAnimalId(Long animalId) { this.animalId = animalId; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Double getSuitabilityScore() { return suitabilityScore; }
    public void setSuitabilityScore(Double suitabilityScore) { this.suitabilityScore = suitabilityScore; }

    public String getMatchCategory() { return matchCategory; }
    public void setMatchCategory(String matchCategory) { this.matchCategory = matchCategory; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getWeatherSnapshot() { return weatherSnapshot; }
    public void setWeatherSnapshot(String weatherSnapshot) { this.weatherSnapshot = weatherSnapshot; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
