package com.ez.systempilot.detective.tools;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class LogQuery {

    @JsonPropertyDescription("可选，按 traceId 过滤")
    private String traceId;

    @JsonPropertyDescription("关键词列表，任一匹配即可")
    private List<String> keywords;

    @JsonPropertyDescription("最大返回行数")
    private Integer maxLines;

    public LogQuery() {
        this.keywords = new ArrayList<>();
    }

    public LogQuery(String traceId, List<String> keywords, Integer maxLines) {
        this.traceId = traceId;
        this.keywords = keywords == null ? new ArrayList<>() : new ArrayList<>(keywords);
        this.maxLines = maxLines;
    }

    public String traceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public List<String> keywords() {
        if (keywords == null) {
            keywords = new ArrayList<>();
        }
        return Collections.unmodifiableList(keywords);
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords == null ? new ArrayList<>() : new ArrayList<>(keywords);
    }

    public Integer maxLines() {
        return maxLines;
    }

    public void setMaxLines(Integer maxLines) {
        this.maxLines = maxLines;
    }
}
