package com.ez.systempilot.test;

import com.ez.systempilot.diagnosis.DiagnosisContext;
import com.ez.systempilot.diagnosis.DiagnosisContextCollector;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DiagnosisContextCollectorTest {

    @Test
    void shouldFilterAndDesensitize() {
        DiagnosisContextCollector collector = new DiagnosisContextCollector("com.ez.app", 2, true);
        Throwable ex = new RuntimeException("user 13812345678 email foo@bar.com id 11010519491231002X");
        ex.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("com.ez.app.Service", "call", "Service.java", 10),
                new StackTraceElement("com.external.Other", "doIt", "Other.java", 20),
                new StackTraceElement("com.ez.app.Helper", "help", "Helper.java", 30)
        });

        DiagnosisContext ctx = collector.collect(ex);

        assertThat(ctx.message()).doesNotContain("13812345678").contains("***");
        assertThat(ctx.filteredStack()).contains("com.ez.app.Service");
        assertThat(ctx.filteredStack()).contains("com.ez.app.Helper");
        assertThat(ctx.filteredStack()).doesNotContain("com.external.Other");
        assertThat(ctx.topClassName()).isEqualTo("com.ez.app.Service");
        assertThat(ctx.topLineNumber()).isEqualTo(10);
    }
}
