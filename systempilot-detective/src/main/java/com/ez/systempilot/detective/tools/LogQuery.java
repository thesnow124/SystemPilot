package com.ez.systempilot.detective.tools;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record LogQuery(
        @JsonPropertyDescription("可选，按 traceId 过滤") String traceId,
        @JsonPropertyDescription("关键词列表，任一匹配即可") List<String> keywords,
        @JsonPropertyDescription("最大返回行数") Integer maxLines) {

    public LogQuery {
        keywords = keywords == null ? List.of() : List.copyOf(keywords);
    }
}
