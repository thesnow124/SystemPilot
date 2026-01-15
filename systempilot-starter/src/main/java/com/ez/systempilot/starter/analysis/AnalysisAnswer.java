package com.ez.systempilot.starter.analysis;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class AnalysisAnswer {

    private String summary;

    @JsonProperty("tech_root_cause")
    private String techRootCause;

    @JsonProperty("data_evidence")
    private String dataEvidence;

    @JsonProperty("user_friendly")
    private String userFriendly;

    private String suggestion;

    @JsonProperty("raw_stack")
    private String rawStack;

    @JsonProperty("code_excerpt")
    private String codeExcerpt;

    private String decision;

    @JsonProperty("log_evidence")
    private List<String> logEvidence;

    @JsonProperty("data_points")
    private List<String> dataPoints;

    @JsonProperty("code_evidence")
    private List<String> codeEvidence;

    @JsonProperty("doc_refs")
    private List<String> docRefs;

    @JsonProperty("tech_paths")
    private List<String> techPaths;

    @JsonProperty("raw_trace")
    private String rawTrace;

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getTechRootCause() {
        return techRootCause;
    }

    public void setTechRootCause(String techRootCause) {
        this.techRootCause = techRootCause;
    }

    public String getDataEvidence() {
        return dataEvidence;
    }

    public void setDataEvidence(String dataEvidence) {
        this.dataEvidence = dataEvidence;
    }

    public String getUserFriendly() {
        return userFriendly;
    }

    public void setUserFriendly(String userFriendly) {
        this.userFriendly = userFriendly;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getRawStack() {
        return rawStack;
    }

    public void setRawStack(String rawStack) {
        this.rawStack = rawStack;
    }

    public String getCodeExcerpt() {
        return codeExcerpt;
    }

    public void setCodeExcerpt(String codeExcerpt) {
        this.codeExcerpt = codeExcerpt;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public List<String> getLogEvidence() {
        return logEvidence;
    }

    public void setLogEvidence(List<String> logEvidence) {
        this.logEvidence = logEvidence;
    }

    public List<String> getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(List<String> dataPoints) {
        this.dataPoints = dataPoints;
    }

    public List<String> getCodeEvidence() {
        return codeEvidence;
    }

    public void setCodeEvidence(List<String> codeEvidence) {
        this.codeEvidence = codeEvidence;
    }

    public List<String> getDocRefs() {
        return docRefs;
    }

    public void setDocRefs(List<String> docRefs) {
        this.docRefs = docRefs;
    }

    public List<String> getTechPaths() {
        return techPaths;
    }

    public void setTechPaths(List<String> techPaths) {
        this.techPaths = techPaths;
    }

    public String getRawTrace() {
        return rawTrace;
    }

    public void setRawTrace(String rawTrace) {
        this.rawTrace = rawTrace;
    }
}
