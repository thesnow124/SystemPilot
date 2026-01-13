package com.ez.systempilot.detective.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;

public class InvestigationRequest {

    @NotBlank(message = "question must not be blank")
    private String question;
    private String traceId;
    private Long userId;
    private List<String> hints;

    public InvestigationRequest() {
        this.hints = new ArrayList<>();
    }

    public InvestigationRequest(String question, String traceId, Long userId, List<String> hints) {
        this.question = question;
        this.traceId = traceId;
        this.userId = userId;
        this.hints = hints == null ? new ArrayList<>() : new ArrayList<>(hints);
    }

    public String question() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String traceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Long userId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<String> hints() {
        if (hints == null) {
            hints = new ArrayList<>();
        }
        return hints;
    }

    public void setHints(List<String> hints) {
        this.hints = hints == null ? new ArrayList<>() : new ArrayList<>(hints);
    }
}
