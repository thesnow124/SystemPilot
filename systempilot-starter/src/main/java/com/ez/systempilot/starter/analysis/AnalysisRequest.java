package com.ez.systempilot.starter.analysis;

import java.util.List;

public class AnalysisRequest {

    private String question;
    private String traceId;
    private Long userId;
    private List<String> hints;
    private String exceptionType;
    private String exceptionMessage;
    private String filteredStack;

    public AnalysisRequest() {
    }

    public AnalysisRequest(String question, String traceId, Long userId, List<String> hints,
            String exceptionType, String exceptionMessage, String filteredStack) {
        this.question = question;
        this.traceId = traceId;
        this.userId = userId;
        this.hints = hints;
        this.exceptionType = exceptionType;
        this.exceptionMessage = exceptionMessage;
        this.filteredStack = filteredStack;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<String> getHints() {
        return hints;
    }

    public void setHints(List<String> hints) {
        this.hints = hints;
    }

    public String getExceptionType() {
        return exceptionType;
    }

    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }

    public String getFilteredStack() {
        return filteredStack;
    }

    public void setFilteredStack(String filteredStack) {
        this.filteredStack = filteredStack;
    }
}
