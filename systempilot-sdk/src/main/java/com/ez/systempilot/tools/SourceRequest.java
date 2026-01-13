package com.ez.systempilot.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("SourceRequest")
public class SourceRequest {

    @JsonPropertyDescription("Java类全名，如 com.example.Demo")
    private String className;

    @JsonPropertyDescription("目标行号，从1开始")
    private int lineNumber;

    @JsonPropertyDescription("上下文行数，可选")
    private Integer contextSize;

    public SourceRequest() {
    }

    public SourceRequest(String className, int lineNumber, Integer contextSize) {
        this.className = className;
        this.lineNumber = lineNumber;
        this.contextSize = contextSize;
    }

    public String className() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public int lineNumber() {
        return lineNumber;
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public Integer contextSize() {
        return contextSize;
    }

    public void setContextSize(Integer contextSize) {
        this.contextSize = contextSize;
    }
}
