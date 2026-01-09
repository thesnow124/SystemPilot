package com.ez.systempilot.api;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple AI health check to validate ChatClient connectivity and basic Q/A.
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    private final ChatClient chatClient;

    public HealthController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/ai")
    public ResponseEntity<HealthResponse> aiHealth() {
        try {
            String content = chatClient.prompt()
                    .user("ping")
                    .call()
                    .content();
            return ResponseEntity.ok(new HealthResponse("ok", content));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new HealthResponse("error", "AI call failed: " + ex.getMessage()));
        }
    }

    public record HealthResponse(String status, String detail) {
    }
}
