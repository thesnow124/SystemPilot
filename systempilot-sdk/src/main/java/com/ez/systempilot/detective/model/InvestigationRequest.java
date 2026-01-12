package com.ez.systempilot.detective.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record InvestigationRequest(
        @NotBlank(message = "question must not be blank")
        String question,
        String traceId,
        Long userId,
        List<String> hints) {

    public InvestigationRequest {
        if (hints == null) {
            hints = List.of();
        }
    }
}
