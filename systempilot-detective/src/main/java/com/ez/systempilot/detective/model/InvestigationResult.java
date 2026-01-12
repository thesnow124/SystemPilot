package com.ez.systempilot.detective.model;

import java.util.List;

public record InvestigationResult(
        String summary,
        InvestigationDecision decision,
        List<String> logEvidence,
        List<String> dataPoints,
        List<String> codeEvidence,
        List<String> docRefs,
        List<String> techPaths,
        String suggestion,
        String rawTrace) {

    public InvestigationResult {
        logEvidence = logEvidence == null ? List.of() : List.copyOf(logEvidence);
        dataPoints = dataPoints == null ? List.of() : List.copyOf(dataPoints);
        codeEvidence = codeEvidence == null ? List.of() : List.copyOf(codeEvidence);
        docRefs = docRefs == null ? List.of() : List.copyOf(docRefs);
        techPaths = techPaths == null ? List.of() : List.copyOf(techPaths);
    }
}
