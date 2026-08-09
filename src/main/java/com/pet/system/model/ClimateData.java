package com.pet.system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "climate_data")
public class ClimateData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String location;

    @Column(name = "climate_type")
    private String climateType; // e.g. Tropical, Arid, Temperate, Polar

    private String season;

    @Column(name = "avg_temp")
    private Double avgTemp;

    @Column(name = "avg_humidity")
    private Double avgHumidity;

    @Column(name = "avg_rainfall")
    private Double avgRainfall;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public ClimateData() {}

    public ClimateData(String location, String climateType, String season, Double avgTemp, Double avgHumidity, Double avgRainfall) {
        this.location = location;
        this.climateType = climateType;
        this.season = season;
        this.avgTemp = avgTemp;
        this.avgHumidity = avgHumidity;
        this.avgRainfall = avgRainfall;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getClimateType() { return climateType; }
    public void setClimateType(String climateType) { this.climateType = climateType; }

    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }

    public Double getAvgTemp() { return avgTemp; }
    public void setAvgTemp(Double avgTemp) { this.avgTemp = avgTemp; }

    public Double getAvgHumidity() { return avgHumidity; }
    public void setAvgHumidity(Double avgHumidity) { this.avgHumidity = avgHumidity; }

    public Double getAvgRainfall() { return avgRainfall; }
    public void setAvgRainfall(Double avgRainfall) { this.avgRainfall = avgRainfall; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
