package com.profresumebuilder.controller;

import com.profresumebuilder.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/improve-bullet")
    public ResponseEntity<?> improveBullet(@RequestBody Map<String, String> payload) {
        String bullet = payload.getOrDefault("bullet", "");
        String result = aiService.improveBullet(bullet);
        return ResponseEntity.ok(Map.of("result", result));
    }

    @PostMapping("/generate-summary")
    public ResponseEntity<?> generateSummary(@RequestBody Map<String, String> payload) {
        String text = payload.getOrDefault("text", "");
        String result = aiService.generateSummary(text);
        return ResponseEntity.ok(Map.of("result", result));
    }

    @PostMapping("/ats-keywords")
    public ResponseEntity<?> atsKeywords(@RequestBody Map<String, String> payload) {
        String text = payload.getOrDefault("text", "");
        String result = aiService.extractKeywords(text);
        return ResponseEntity.ok(Map.of("result", result));
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> payload) {
        String message = payload.getOrDefault("message", "");
        String result = aiService.chat(message);
        return ResponseEntity.ok(Map.of("result", result));
    }
}
