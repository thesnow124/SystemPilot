package com.ez.systempilot.diagnosis;

public record DiagnosisContext(
        String exceptionType,
        String message,
        String filteredStack,
        String topClassName,
        Integer topLineNumber) {
}
