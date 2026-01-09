package com.ez.systempilot.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("SourceRequest")
public record SourceRequest(
        @JsonPropertyDescription("Java类全名，如 com.example.Demo") String className,
        @JsonPropertyDescription("目标行号，从1开始") int lineNumber,
        @JsonPropertyDescription("上下文行数，可选") Integer contextSize) {
}
