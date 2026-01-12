package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record SourceRequest(
        @JsonPropertyDescription("Java类全名，如 com.example.Demo") String className,
        @JsonPropertyDescription("目标行号，从1开始") Integer lineNumber,
        @JsonPropertyDescription("上下文行数，可选") Integer contextSize) {
}
