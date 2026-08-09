package com.pet.system.controller;

import com.pet.system.model.Feedback;
import com.pet.system.repository.FeedbackRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    public FeedbackController(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        String email = request.get("email");
        String message = request.get("message");

        if (name == null || email == null || message == null || name.trim().isEmpty() || email.trim().isEmpty() || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Name, email, and message content are required."));
        }

        try {
            Feedback feedback = new Feedback(name, email, message);
            feedbackRepository.save(feedback);
            return ResponseEntity.ok(Map.of("message", "Thank you! Your feedback has been received."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error saving feedback: " + e.getMessage()));
        }
    }
}
