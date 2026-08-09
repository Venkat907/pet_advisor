package com.pet.system.controller;

import com.pet.system.model.Animal;
import com.pet.system.model.Report;
import com.pet.system.model.User;
import com.pet.system.repository.AnimalRepository;
import com.pet.system.repository.ReportRepository;
import com.pet.system.repository.UserRepository;
import com.pet.system.service.ClimateSuitabilityEngine;
import com.pet.system.service.ReportService;
import com.pet.system.service.WeatherService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final AnimalRepository animalRepository;
    private final WeatherService weatherService;
    private final ClimateSuitabilityEngine suitabilityEngine;
    private final ReportService reportService;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public ReportController(AnimalRepository animalRepository, WeatherService weatherService, 
                            ClimateSuitabilityEngine suitabilityEngine, ReportService reportService,
                            ReportRepository reportRepository, UserRepository userRepository) {
        this.animalRepository = animalRepository;
        this.weatherService = weatherService;
        this.suitabilityEngine = suitabilityEngine;
        this.reportService = reportService;
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/download")
    public ResponseEntity<?> downloadReport(@RequestParam Long animalId, @RequestParam String location) {
        Optional<Animal> animalOpt = animalRepository.findById(animalId);
        if (animalOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Animal not found");
        }

        try {
            // Get weather conditions
            Map<String, Object> weather = weatherService.getWeather(location);
            double temp = ((Number) weather.get("temperature")).doubleValue();
            double humidity = ((Number) weather.get("humidity")).doubleValue();
            double rainfall = ((Number) weather.get("rainfall")).doubleValue();
            double altitude = ((Number) weather.get("altitude")).doubleValue();

            Animal animal = animalOpt.get();
            ClimateSuitabilityEngine.SuitabilityResult result = suitabilityEngine.calculateSuitability(animal, temp, humidity, rainfall, altitude);

            // Generate PDF bytes
            byte[] pdfBytes = reportService.generatePdfReport(location, weather, animal, result);

            // Log report download to DB if user is authenticated
            try {
                String email = SecurityContextHolder.getContext().getAuthentication().getName();
                if (email != null && !"anonymousUser".equals(email)) {
                    Optional<User> userOpt = userRepository.findByEmail(email);
                    if (userOpt.isPresent()) {
                        Report reportLog = new Report(userOpt.get().getId(), "downloads/suitability_report_" + animal.getName().replace(" ", "_") + ".pdf", location);
                        reportRepository.save(reportLog);
                    }
                }
            } catch (Exception e) {
                // ignore if anonymous
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = String.format("suitability_report_%s.pdf", animal.getName().replace(" ", "_").toLowerCase());
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error exporting report: " + e.getMessage());
        }
    }
}
