package com.ez.systempilot.detective.api;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.ez.systempilot.detective.model.InvestigationDecision;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.model.InvestigationStatus;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.service.AiInvestigationService;
import com.ez.systempilot.detective.tools.FileListTool;
import com.ez.systempilot.detective.config.SchemaCacheLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Primary;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InvestigationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateAndQueryInvestigation() throws Exception {
        String response = mockMvc.perform(post("/pilot/investigate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"why?\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.requestId").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String requestId = response.replaceAll(".*\"requestId\":\"([^\"]+)\".*", "$1");
        InvestigationResponse finalResp = waitForDone(requestId);
        assertThat(finalResp.status()).isEqualTo(InvestigationStatus.DONE);
        assertThat(finalResp.result()).isNotNull();
    }

    @Test
    void shouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/pilot/investigate/unknown-id"))
                .andExpect(status().isNotFound());
    }

    private InvestigationResponse waitForDone(String requestId) throws Exception {
        long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(2);
        while (System.currentTimeMillis() < deadline) {
            var mvcResult = mockMvc.perform(get("/pilot/investigate/" + requestId))
                    .andExpect(status().isOk())
                    .andReturn();
            String body = mvcResult.getResponse().getContentAsString();
            InvestigationStatus status = body.contains("\"DONE\"") ? InvestigationStatus.DONE
                    : body.contains("\"FAILED\"") ? InvestigationStatus.FAILED
                    : InvestigationStatus.PROCESSING;
            if (status == InvestigationStatus.DONE || status == InvestigationStatus.FAILED) {
                // naive parsing for test purposes
                return new InvestigationResponse(requestId, status, body, null);
            }
            Thread.sleep(100);
        }
        return new InvestigationResponse(requestId, InvestigationStatus.FAILED, null, "timeout");
    }

    @TestConfiguration
    static class StubConfig {
        @Bean
        @Primary
        AiInvestigationService aiInvestigationService(ObjectMapper mapper, SchemaCacheLoader schemaCacheLoader, FileListTool fileListTool) {
            return new AiInvestigationService(null, mapper, schemaCacheLoader, fileListTool, "test", "") {
                @Override
                public InvestigationResult investigate(String requestId, InvestigationRequest request) {
                    return new InvestigationResult(
                            "ok",
                            InvestigationDecision.WILL_FAIL,
                            List.of("log evidence"),
                            List.of("data evidence"),
                            List.of("code evidence"),
                            List.of(),
                            List.of(),
                            "fix it",
                            "trace-x");
                }
            };
        }
    }
}
