package com.ez.systempilot.test;

import com.ez.systempilot.diagnosis.AiDiagnosisResult;
import com.ez.systempilot.diagnosis.AiDoctorService;
import com.ez.systempilot.diagnosis.DiagnosisContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "systempilot.ai.force-fallback=false")
@ActiveProfiles("test")
class AiDoctorServiceTest {

    @Autowired
    private AiDoctorService aiDoctorService;

    @Test
    void shouldReturnFallbackWhenDisabled() {
        DiagnosisContext ctx = new DiagnosisContext("ex", "msg", "stack", "com.ez.Foo", 10);
        AiDiagnosisResult result = aiDoctorService.diagnose(ctx);
        assertThat(result.summary()).contains("AI诊断暂不可用");
        assertThat(result.rawStack()).contains("stack");
    }
}
