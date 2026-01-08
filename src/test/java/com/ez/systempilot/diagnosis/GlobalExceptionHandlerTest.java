package com.ez.systempilot.diagnosis;

import java.io.IOException;
import java.util.UUID;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    private static final MockWebServer mockWebServer;

    static {
        try {
            mockWebServer = new MockWebServer();
            mockWebServer.start();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start MockWebServer", e);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.openai.base-url", () -> mockWebServer.url("/").toString());
        registry.add("spring.ai.openai.api-key", () -> "test-key");
        registry.add("spring.ai.openai.chat.options.model", () -> "gpt-3.5-turbo");
        registry.add("spring.ai.openai.chat.options.temperature", () -> "0");
        registry.add("spring.ai.openai.connection-timeout", () -> "500ms");
        registry.add("spring.ai.openai.read-timeout", () -> "500ms");
        registry.add("spring.ai.retry.max-attempts", () -> "1");
        registry.add("spring.ai.retry.backoff.initial-interval", () -> "10ms");
        registry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:systempilot-diagnosis-" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=0;DB_CLOSE_ON_EXIT=TRUE");
    }

    @AfterAll
    static void shutdown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void shouldReturnAiDiagnosisOnBusinessException() throws Exception {
        mockWebServer.enqueue(new MockResponse()
                .setHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "id": "chatcmpl-123",
                          "object": "chat.completion",
                          "created": 1700000000,
                          "model": "gpt-3.5-turbo",
                          "choices": [
                            {
                              "index": 0,
                              "message": { "role": "assistant", "content": "{\\"summary\\":\\"余额不足\\",\\"techRootCause\\":\\"OrderService.java:line\\",\\"dataEvidence\\":\\"balance=50<100\\",\\"userFriendly\\":\\"余额不足\\",\\"suggestion\\":\\"充值\\",\\"rawStack\\":\\"stack\\",\\"codeExcerpt\\":\\"excerpt\\"}" },
                              "finish_reason": "stop"
                            }
                          ],
                          "usage": { "prompt_tokens": 5, "completion_tokens": 5, "total_tokens": 10 }
                        }
                        """));

        mockMvc.perform(post("/orders/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1001,\"amount\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BALANCE_NOT_ENOUGH"))
                .andExpect(jsonPath("$.aiDiagnosis.summary").value("余额不足"))
                .andExpect(jsonPath("$.aiDiagnosis.techRootCause").value(containsString("OrderService")));
    }

    @Test
    void shouldFallbackWhenAiFails() throws Exception {
        // respond with invalid payload to trigger fallback
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        mockMvc.perform(post("/orders/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1001,\"amount\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BALANCE_NOT_ENOUGH"))
                .andExpect(jsonPath("$.aiDiagnosis.summary").value("AI诊断暂不可用"));
    }
}
