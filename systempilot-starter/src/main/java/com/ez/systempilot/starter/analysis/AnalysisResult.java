package com.ez.systempilot.starter.analysis;

import java.util.Collections;
import java.util.List;

public class AnalysisResult {

    private final String summary;
    private final String techRootCause;
    private final String dataEvidence;
    private final String userFriendly;
    private final String suggestion;
    private final String rawStack;
    private final String codeExcerpt;
    private final AnalysisDecision decision;
    private final List<String> logEvidence;
    private final List<String> dataPoints;
    private final List<String> codeEvidence;
    private final List<String> docRefs;
    private final List<String> techPaths;
    private final String rawTrace;

    public AnalysisResult(String summary,
            String techRootCause,
            String dataEvidence,
            String userFriendly,
            String suggestion,
            String rawStack,
            String codeExcerpt,
            AnalysisDecision decision,
            List<String> logEvidence,
            List<String> dataPoints,
            List<String> codeEvidence,
            List<String> docRefs,
            List<String> techPaths,
            String rawTrace) {
        this.summary = summary;
        this.techRootCause = techRootCause;
        this.dataEvidence = dataEvidence;
        this.userFriendly = userFriendly;
        this.suggestion = suggestion;
        this.rawStack = rawStack;
        this.codeExcerpt = codeExcerpt;
        this.decision = decision;
        this.logEvidence = logEvidence == null ? Collections.emptyList() : logEvidence;
        this.dataPoints = dataPoints == null ? Collections.emptyList() : dataPoints;
        this.codeEvidence = codeEvidence == null ? Collections.emptyList() : codeEvidence;
        this.docRefs = docRefs == null ? Collections.emptyList() : docRefs;
        this.techPaths = techPaths == null ? Collections.emptyList() : techPaths;
        this.rawTrace = rawTrace;
    }

    public static AnalysisResult fallback(String summary) {
        return new AnalysisResult(summary, null, null, null, null, null, null, AnalysisDecision.UNCERTAIN,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
                Collections.emptyList(), null);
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

    public AnalysisDecision getDecision() {
        return decision;
    }

    public List<String> getLogEvidence() {
        return logEvidence;
    }

    public List<String> getDataPoints() {
        return dataPoints;
    }

    public List<String> getCodeEvidence() {
        return codeEvidence;
    }

    public List<String> getDocRefs() {
        return docRefs;
    }

    public List<String> getTechPaths() {
        return techPaths;
    }

    public String getRawTrace() {
        return rawTrace;
    }
}
