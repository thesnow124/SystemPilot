package com.ez.systempilot.starter.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LogQuery {

    @JsonPropertyDescription("可选，按 traceId 过滤")
    private String traceId;

    @JsonPropertyDescription("关键词列表，任一匹配即可")
    private List<String> keywords = new ArrayList<>();

    @JsonPropertyDescription("最大返回行数")
    private Integer maxLines;

    public LogQuery() {
    }

    public LogQuery(String traceId, List<String> keywords, Integer maxLines) {
        this.traceId = traceId;
        this.keywords = keywords == null ? new ArrayList<>() : new ArrayList<>(keywords);
        this.maxLines = maxLines;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public List<String> getKeywords() {
        return keywords == null ? Collections.emptyList() : Collections.unmodifiableList(keywords);
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords == null ? new ArrayList<>() : new ArrayList<>(keywords);
    }

    public Integer getMaxLines() {
        return maxLines;
    }

    public void setMaxLines(Integer maxLines) {
        this.maxLines = maxLines;
    }
}
