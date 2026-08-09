package com.pet.system.service;

import com.pet.system.model.Animal;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ClimateSuitabilityEngine {

    public static class SuitabilityResult {
        private int score;
        private String category;
        private String explanation;
        private List<String> reasons;
        private Map<String, Object> breakdown;

        public SuitabilityResult(int score, String category, String explanation, List<String> reasons, Map<String, Object> breakdown) {
            this.score = score;
            this.category = category;
            this.explanation = explanation;
            this.reasons = reasons;
            this.breakdown = breakdown;
        }

        public int getScore() { return score; }
        public String getCategory() { return category; }
        public String getExplanation() { return explanation; }
        public List<String> getReasons() { return reasons; }
        public Map<String, Object> getBreakdown() { return breakdown; }
    }

    public SuitabilityResult calculateSuitability(Animal animal, double temp, double humidity, double rainfall, double altitude) {
        List<String> reasons = new ArrayList<>();
        Map<String, Object> breakdown = new HashMap<>();

        // 1. Temperature Compatibility (Weight: 40%)
        double tempScore = 100.0;
        if (temp < animal.getTempMin()) {
            double diff = animal.getTempMin() - temp;
            tempScore = Math.max(0, 100 - (diff * 5.0));
            reasons.add(String.format("Local temperature (%.1f°C) is colder than %s's preferred minimum (%.1f°C).", temp, animal.getName(), animal.getTempMin()));
        } else if (temp > animal.getTempMax()) {
            double diff = temp - animal.getTempMax();
            tempScore = Math.max(0, 100 - (diff * 5.0));
            reasons.add(String.format("Local temperature (%.1f°C) is hotter than %s's preferred maximum (%.1f°C).", temp, animal.getName(), animal.getTempMax()));
        } else {
            reasons.add(String.format("Temperature (%.1f°C) is in the optimal comfort zone (%.1f°C to %.1f°C).", temp, animal.getTempMin(), animal.getTempMax()));
        }
        breakdown.put("temperatureScore", (int) tempScore);

        // 2. Humidity Compatibility (Weight: 25%)
        double humidityScore = 100.0;
        if (humidity < animal.getHumidityMin()) {
            double diff = animal.getHumidityMin() - humidity;
            humidityScore = Math.max(0, 100 - (diff * 2.0));
            reasons.add(String.format("Local humidity (%.0f%%) is drier than %s's preferred minimum (%.0f%%).", humidity, animal.getName(), animal.getHumidityMin()));
        } else if (humidity > animal.getHumidityMax()) {
            double diff = humidity - animal.getHumidityMax();
            humidityScore = Math.max(0, 100 - (diff * 2.0));
            reasons.add(String.format("Local humidity (%.0f%%) is more humid than %s's preferred maximum (%.0f%%).", humidity, animal.getName(), animal.getHumidityMax()));
        } else {
            reasons.add(String.format("Humidity (%.0f%%) matches the optimal range (%.0f%% to %.0f%%).", humidity, animal.getHumidityMin(), animal.getHumidityMax()));
        }
        breakdown.put("humidityScore", (int) humidityScore);

        // 3. Rainfall Compatibility (Weight: 20%)
        double rainfallScore = 100.0;
        if (rainfall < animal.getRainfallMin()) {
            double diff = animal.getRainfallMin() - rainfall;
            rainfallScore = Math.max(0, 100 - (diff * 1.5));
            reasons.add(String.format("Annual rainfall estimate (%.0fmm) is below the preferred minimum (%.0fmm).", rainfall, animal.getRainfallMin()));
        } else if (rainfall > animal.getRainfallMax()) {
            double diff = rainfall - animal.getRainfallMax();
            rainfallScore = Math.max(0, 100 - (diff * 1.5));
            reasons.add(String.format("Annual rainfall estimate (%.0fmm) exceeds the preferred maximum (%.0fmm).", rainfall, animal.getRainfallMax()));
        } else {
            reasons.add(String.format("Rainfall levels (%.0fmm) match environmental requirements (%.0fmm to %.0fmm).", rainfall, animal.getRainfallMin(), animal.getRainfallMax()));
        }
        breakdown.put("rainfallScore", (int) rainfallScore);

        // 4. Altitude Compatibility (Weight: 15%)
        double altitudeScore = 100.0;
        if (altitude < animal.getAltitudeMin()) {
            double diff = animal.getAltitudeMin() - altitude;
            altitudeScore = Math.max(0, 100 - (diff * 0.1));
            reasons.add(String.format("Regional altitude (%.0fm) is below preferred elevation (%.0fm).", altitude, animal.getAltitudeMin()));
        } else if (altitude > animal.getAltitudeMax()) {
            double diff = altitude - animal.getAltitudeMax();
            altitudeScore = Math.max(0, 100 - (diff * 0.1));
            reasons.add(String.format("Regional altitude (%.0fm) is higher than preferred elevation (%.0fm).", altitude, animal.getAltitudeMax()));
        } else {
            reasons.add(String.format("Altitude (%.0fm) is within native limits (%.0fm to %.0fm).", altitude, animal.getAltitudeMin(), animal.getAltitudeMax()));
        }
        breakdown.put("altitudeScore", (int) altitudeScore);

        // Calculate Weighted Score
        double rawScore = (tempScore * 0.40) + (humidityScore * 0.25) + (rainfallScore * 0.20) + (altitudeScore * 0.15);
        int finalScore = (int) Math.round(rawScore);

        // Category Classification
        String category;
        String explanation;
        if (finalScore >= 90) {
            category = "Excellent Match";
            explanation = String.format("🟢 The climate is highly suitable for %s. They can comfortably thrive in this region with normal care and basic shelter.", animal.getName());
        } else if (finalScore >= 70) {
            category = "Good Match";
            explanation = String.format("🟡 %s is suitable but may require seasonal attention during extreme weather months (e.g. heating, ventilation, or extra water).", animal.getName());
        } else if (finalScore >= 50) {
            category = "Moderate Match";
            explanation = String.format("🟠 %s can adapt to this region, but they will require significant active environmental management (air conditioning, humidifiers, or reinforced shelter).", animal.getName());
        } else {
            category = "Not Recommended";
            explanation = String.format("🔴 The climate is not suitable for %s. Keeping them in this region may cause chronic stress, heatstroke, or respiratory issues.", animal.getName());
        }

        return new SuitabilityResult(finalScore, category, explanation, reasons, breakdown);
    }
}
