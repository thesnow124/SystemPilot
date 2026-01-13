package com.ez.systempilot.diagnosis;

import java.util.Objects;

public class AiDiagnosisResult {

    private final String summary;
    private final String techRootCause;
    private final String dataEvidence;
    private final String userFriendly;
    private final String suggestion;
    private final String rawStack;
    private final String codeExcerpt;

    public AiDiagnosisResult(String summary, String techRootCause, String dataEvidence, String userFriendly,
            String suggestion, String rawStack, String codeExcerpt) {
        this.summary = summary;
        this.techRootCause = techRootCause;
        this.dataEvidence = dataEvidence;
        this.userFriendly = userFriendly;
        this.suggestion = suggestion;
        this.rawStack = rawStack;
        this.codeExcerpt = codeExcerpt;
    }

    public String summary() {
        return summary;
    }

    public String techRootCause() {
        return techRootCause;
    }

    public String dataEvidence() {
        return dataEvidence;
    }

    public String userFriendly() {
        return userFriendly;
    }

    public String suggestion() {
        return suggestion;
    }

    public String rawStack() {
        return rawStack;
    }

    public String codeExcerpt() {
        return codeExcerpt;
    }

    public String getSummary() {
        return summary;
    }

    public String getTechRootCause() {
        return techRootCause;
    }

    public String getDataEvidence() {
        return dataEvidence;
    }

    public String getUserFriendly() {
        return userFriendly;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public String getRawStack() {
        return rawStack;
    }

    public String getCodeExcerpt() {
        return codeExcerpt;
    }

    public static AiDiagnosisResult fallback(String rawStack, String reason) {
        return new AiDiagnosisResult(
                "AI诊断暂不可用",
                reason,
                null,
                "系统正在分析错误，请稍后重试",
                null,
                rawStack,
                null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AiDiagnosisResult)) {
            return false;
        }
        AiDiagnosisResult that = (AiDiagnosisResult) o;
        return Objects.equals(summary, that.summary)
                && Objects.equals(techRootCause, that.techRootCause)
                && Objects.equals(dataEvidence, that.dataEvidence)
                && Objects.equals(userFriendly, that.userFriendly)
                && Objects.equals(suggestion, that.suggestion)
                && Objects.equals(rawStack, that.rawStack)
                && Objects.equals(codeExcerpt, that.codeExcerpt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(summary, techRootCause, dataEvidence, userFriendly, suggestion, rawStack, codeExcerpt);
    }

    @Override
    public String toString() {
        return "AiDiagnosisResult{" +
                "summary='" + summary + '\'' +
                ", techRootCause='" + techRootCause + '\'' +
                ", dataEvidence='" + dataEvidence + '\'' +
                ", userFriendly='" + userFriendly + '\'' +
                ", suggestion='" + suggestion + '\'' +
                ", rawStack='" + rawStack + '\'' +
                ", codeExcerpt='" + codeExcerpt + '\'' +
                '}';
    }
}
