package com.ez.systempilot.starter.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class SourceSnippetRequest {

    @JsonPropertyDescription("Java类全名，如 com.example.Demo")
    private String className;

    @JsonPropertyDescription("目标行号，从1开始")
    private Integer lineNumber;

    @JsonPropertyDescription("上下文行数，可选")
    private Integer contextSize;

    public SourceSnippetRequest() {
    }

    public SourceSnippetRequest(String className, Integer lineNumber, Integer contextSize) {
        this.className = className;
        this.lineNumber = lineNumber;
        this.contextSize = contextSize;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public Integer getContextSize() {
        return contextSize;
    }

    public void setContextSize(Integer contextSize) {
        this.contextSize = contextSize;
    }
}
