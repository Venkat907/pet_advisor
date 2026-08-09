package com.pet.system.controller;

import com.pet.system.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentWeather(@RequestParam String location) {
        if (location == null || location.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Location is required."));
        }
        
        try {
            Map<String, Object> weather = weatherService.getWeather(location);
            return ResponseEntity.ok(weather);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error fetching weather data: " + e.getMessage()));
        }
    }
}
