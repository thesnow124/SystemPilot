package com.ez.systempilot.api;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minimal AI debug endpoint to validate DeepSeek connectivity.
 */
@RestController
@RequestMapping("/debug")
public class DebugAiController {

    private final ChatClient chatClient;

    public DebugAiController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("/ai")
    public ResponseEntity<DebugAiResponse> chat(@RequestBody DebugAiRequest request) {
        if (request == null || !StringUtils.hasText(request.message())) {
            return ResponseEntity.badRequest().body(new DebugAiResponse("message must not be blank"));
        }
        try {
            String content = chatClient.prompt()
                    .system("You are a helpful assistant.")
                    .user(request.message())
                    .call()
                    .content();
            return ResponseEntity.ok(new DebugAiResponse(content));
        } catch (Exception ex) {
            return ResponseEntity.internalServerError()
                    .body(new DebugAiResponse("AI call failed: " + ex.getMessage()));
        }
    }

    public record DebugAiRequest(String message) {
    }

    public record DebugAiResponse(String answer) {
    }
}
