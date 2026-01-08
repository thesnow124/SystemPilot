package com.ez.systempilot.diagnosis;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DiagnosisContextCollectorTest {

    @Test
    void shouldFilterByAllowedPackagesAndLimitDepth() {
        DiagnosisContextCollector collector = new DiagnosisContextCollector("com.ez.app", 2, true);
        Throwable ex = new RuntimeException("boom");
        ex.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("com.ez.app.Service", "call", "Service.java", 10),
                new StackTraceElement("com.external.Other", "doIt", "Other.java", 20),
                new StackTraceElement("com.ez.app.Helper", "help", "Helper.java", 30)
        });

        DiagnosisContext ctx = collector.collect(ex);

        assertThat(ctx.filteredStack()).contains("com.ez.app.Service");
        assertThat(ctx.filteredStack()).contains("com.ez.app.Helper");
        assertThat(ctx.filteredStack()).doesNotContain("com.external.Other");
        assertThat(ctx.filteredStack().lines().count()).isEqualTo(2);
        assertThat(ctx.topClassName()).isEqualTo("com.ez.app.Service");
        assertThat(ctx.topLineNumber()).isEqualTo(10);
    }

    @Test
    void shouldFallbackWhenNoAllowedMatches() {
        DiagnosisContextCollector collector = new DiagnosisContextCollector("com.missing", 1, true);
        Throwable ex = new IllegalStateException("oops");
        ex.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("org.springframework.boot.App", "run", "App.java", 5)
        });

        DiagnosisContext ctx = collector.collect(ex);

        assertThat(ctx.filteredStack()).contains("org.springframework.boot.App");
        assertThat(ctx.topClassName()).isEqualTo("org.springframework.boot.App");
    }

    @Test
    void shouldDesensitizePhoneEmailId() {
        DiagnosisContextCollector collector = new DiagnosisContextCollector("com.ez", 3, true);
        Throwable ex = new RuntimeException("user 13812345678 email foo@bar.com id 11010519491231002X");
        ex.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("com.ez.Service", "call", "Service.java", 1)
        });

        DiagnosisContext ctx = collector.collect(ex);

        assertThat(ctx.message()).doesNotContain("13812345678");
        assertThat(ctx.message()).doesNotContain("foo@bar.com");
        assertThat(ctx.message()).doesNotContain("11010519491231002X");
        assertThat(ctx.message()).contains("***");
    }
}
