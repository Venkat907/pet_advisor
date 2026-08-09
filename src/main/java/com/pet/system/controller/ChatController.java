package com.pet.system.controller;

import com.pet.system.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<?> sendChatMessage(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.ok(Map.of("response", "Message content is required."));
        }

        try {
            String response = chatService.getChatResponse(message);
            if (response == null) {
                response = "Error: Chat service returned a null response.";
            }
            return ResponseEntity.ok(Map.of("response", response));
        } catch (Throwable e) {
            StringBuilder sb = new StringBuilder();
            sb.append("⚠️ System Error in Controller: ").append(e.toString()).append("\n");
            for (StackTraceElement ste : e.getStackTrace()) {
                sb.append(ste.toString()).append("\n");
            }
            return ResponseEntity.ok(Map.of("response", sb.toString()));
        }
    }
}
