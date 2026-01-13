package com.ez.systempilot.detective.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class InvestigationResult {

    private final String summary;
    private final InvestigationDecision decision;
    private final List<String> logEvidence;
    private final List<String> dataPoints;
    private final List<String> codeEvidence;
    private final List<String> docRefs;
    private final List<String> techPaths;
    private final String suggestion;
    private final String rawTrace;

    public InvestigationResult(String summary, InvestigationDecision decision, List<String> logEvidence,
            List<String> dataPoints, List<String> codeEvidence, List<String> docRefs, List<String> techPaths,
            String suggestion, String rawTrace) {
        this.summary = summary;
        this.decision = decision;
        this.logEvidence = wrapList(logEvidence);
        this.dataPoints = wrapList(dataPoints);
        this.codeEvidence = wrapList(codeEvidence);
        this.docRefs = wrapList(docRefs);
        this.techPaths = wrapList(techPaths);
        this.suggestion = suggestion;
        this.rawTrace = rawTrace;
    }

    private List<String> wrapList(List<String> input) {
        if (input == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(input));
    }

    public String summary() {
        return summary;
    }

    public InvestigationDecision decision() {
        return decision;
    }

    public List<String> logEvidence() {
        return logEvidence;
    }

    public List<String> dataPoints() {
        return dataPoints;
    }

    public List<String> codeEvidence() {
        return codeEvidence;
    }

    public List<String> docRefs() {
        return docRefs;
    }

    public List<String> techPaths() {
        return techPaths;
    }

    public String suggestion() {
        return suggestion;
    }

    public String rawTrace() {
        return rawTrace;
    }

    public String getSummary() {
        return summary;
    }

    public InvestigationDecision getDecision() {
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

    public String getSuggestion() {
        return suggestion;
    }

    public String getRawTrace() {
        return rawTrace;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InvestigationResult)) {
            return false;
        }
        InvestigationResult that = (InvestigationResult) o;
        return Objects.equals(summary, that.summary)
                && decision == that.decision
                && Objects.equals(logEvidence, that.logEvidence)
                && Objects.equals(dataPoints, that.dataPoints)
                && Objects.equals(codeEvidence, that.codeEvidence)
                && Objects.equals(docRefs, that.docRefs)
                && Objects.equals(techPaths, that.techPaths)
                && Objects.equals(suggestion, that.suggestion)
                && Objects.equals(rawTrace, that.rawTrace);
    }

    @Override
    public int hashCode() {
        return Objects.hash(summary, decision, logEvidence, dataPoints, codeEvidence, docRefs, techPaths, suggestion,
                rawTrace);
    }

    @Override
    public String toString() {
        return "InvestigationResult{" +
                "summary='" + summary + '\'' +
                ", decision=" + decision +
                ", logEvidence=" + logEvidence +
                ", dataPoints=" + dataPoints +
                ", codeEvidence=" + codeEvidence +
                ", docRefs=" + docRefs +
                ", techPaths=" + techPaths +
                ", suggestion='" + suggestion + '\'' +
                ", rawTrace='" + rawTrace + '\'' +
                '}';
    }
}
