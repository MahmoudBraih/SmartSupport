package com.smartsupport.controller;

import com.smartsupport.service.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> ask(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "La question est obligatoire"));
        }
        String answer = aiService.answerQuestion(question);
        return ResponseEntity.ok(Map.of("answer", answer, "question", question));
    }

    @PostMapping("/classify")
    public ResponseEntity<Map<String, String>> classify(@RequestBody Map<String, String> body) {
        String title       = body.getOrDefault("title", "");
        String description = body.getOrDefault("description", "");
        String priority    = aiService.classifyTicket(title, description);
        return ResponseEntity.ok(Map.of("priority", priority));
    }

    @PostMapping("/webhook/n8n")
    public ResponseEntity<Map<String, Object>> n8nWebhook(@RequestBody Map<String, Object> payload) {
        String question = (String) payload.getOrDefault("question",
                payload.getOrDefault("message", ""));
        if (question.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "No question provided", "status", "error"));
        }
        try {
            String answer = aiService.answerQuestion(question);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "question", question,
                    "answer", answer,
                    "source", "SmartSupport AI"
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("status", "error", "message", e.getMessage()));
        }
    }
}
