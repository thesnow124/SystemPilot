package com.ez.systempilot.test;

import java.util.List;

import com.ez.systempilot.detective.config.SchemaCacheLoader;
import com.ez.systempilot.detective.model.InvestigationDecision;
import com.ez.systempilot.detective.model.InvestigationRequest;
import com.ez.systempilot.detective.model.InvestigationResult;
import com.ez.systempilot.detective.service.AiInvestigationService;
import com.ez.systempilot.detective.tools.FileListTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AiInvestigationServiceTest {

    @Autowired
    private AiInvestigationService service;

    @Autowired
    private SchemaCacheLoader schemaCacheLoader;

    @Autowired
    private FileListTool fileListTool;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void shouldFallbackWhenAiDisabled() {
        InvestigationResult result = service.investigate("rid-1",
                new InvestigationRequest("why fails", "trace-x", 1001L, List.of("hint")));
        assertThat(result.summary()).isNotBlank();
        assertThat(result.decision()).isNotNull();
    }
}
