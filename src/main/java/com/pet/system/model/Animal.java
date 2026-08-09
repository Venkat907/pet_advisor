package com.pet.system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "animals")
public class Animal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "scientific_name")
    private String scientificName;

    @Column(nullable = false)
    private String category; // e.g., Pet, Livestock, Wildlife

    private String breed;

    @Lob
    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    private String habitat;

    @Column(name = "native_region")
    private String nativeRegion;

    private String lifespan;

    @Column(columnDefinition = "TEXT")
    private String food;

    @Column(name = "water_requirement")
    private String waterRequirement;

    @Column(name = "exercise_level")
    private String exerciseLevel; // Low, Medium, High

    @Column(name = "grooming_level")
    private String groomingLevel; // Low, Medium, High

    @Column(name = "shelter_requirement", columnDefinition = "TEXT")
    private String shelterRequirement;

    @Column(name = "maintenance_cost")
    private Double maintenanceCost;

    // Climate Compatibility Attributes
    @Column(name = "temp_min")
    private Double tempMin;

    @Column(name = "temp_max")
    private Double tempMax;

    @Column(name = "humidity_min")
    private Double humidityMin;

    @Column(name = "humidity_max")
    private Double humidityMax;

    @Column(name = "rainfall_min")
    private Double rainfallMin;

    @Column(name = "rainfall_max")
    private Double rainfallMax;

    @Column(name = "altitude_min")
    private Double altitudeMin;

    @Column(name = "altitude_max")
    private Double altitudeMax;

    public Animal() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getHabitat() { return habitat; }
    public void setHabitat(String habitat) { this.habitat = habitat; }

    public String getNativeRegion() { return nativeRegion; }
    public void setNativeRegion(String nativeRegion) { this.nativeRegion = nativeRegion; }

    public String getLifespan() { return lifespan; }
    public void setLifespan(String lifespan) { this.lifespan = lifespan; }

    public String getFood() { return food; }
    public void setFood(String food) { this.food = food; }

    public String getWaterRequirement() { return waterRequirement; }
    public void setWaterRequirement(String waterRequirement) { this.waterRequirement = waterRequirement; }

    public String getExerciseLevel() { return exerciseLevel; }
    public void setExerciseLevel(String exerciseLevel) { this.exerciseLevel = exerciseLevel; }

    public String getGroomingLevel() { return groomingLevel; }
    public void setGroomingLevel(String groomingLevel) { this.groomingLevel = groomingLevel; }

    public String getShelterRequirement() { return shelterRequirement; }
    public void setShelterRequirement(String shelterRequirement) { this.shelterRequirement = shelterRequirement; }

    public Double getMaintenanceCost() { return maintenanceCost; }
    public void setMaintenanceCost(Double maintenanceCost) { this.maintenanceCost = maintenanceCost; }

    public Double getTempMin() { return tempMin; }
    public void setTempMin(Double tempMin) { this.tempMin = tempMin; }

    public Double getTempMax() { return tempMax; }
    public void setTempMax(Double tempMax) { this.tempMax = tempMax; }

    public Double getHumidityMin() { return humidityMin; }
    public void setHumidityMin(Double humidityMin) { this.humidityMin = humidityMin; }

    public Double getHumidityMax() { return humidityMax; }
    public void setHumidityMax(Double humidityMax) { this.humidityMax = humidityMax; }

    public Double getRainfallMin() { return rainfallMin; }
    public void setRainfallMin(Double rainfallMin) { this.rainfallMin = rainfallMin; }

    public Double getRainfallMax() { return rainfallMax; }
    public void setRainfallMax(Double rainfallMax) { this.rainfallMax = rainfallMax; }

    public Double getAltitudeMin() { return altitudeMin; }
    public void setAltitudeMin(Double altitudeMin) { this.altitudeMin = altitudeMin; }

    public Double getAltitudeMax() { return altitudeMax; }
    public void setAltitudeMax(Double altitudeMax) { this.altitudeMax = altitudeMax; }
}
