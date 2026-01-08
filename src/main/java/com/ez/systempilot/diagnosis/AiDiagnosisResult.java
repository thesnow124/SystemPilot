package com.ez.systempilot.diagnosis;

public record AiDiagnosisResult(
        String summary,
        String techRootCause,
        String dataEvidence,
        String userFriendly,
        String suggestion,
        String rawStack,
        String codeExcerpt) {

    public static AiDiagnosisResult fallback(String rawStack, String reason) {
        return new AiDiagnosisResult(
                "AI诊断暂不可用",
                reason,
                null,
                "系统正在分析错误，请稍后重试",
                null,
                rawStack,
                null
        );
    }
}
