package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class DocRequest {

    @JsonPropertyDescription("相对 doc/ 或 README 路径，例如 rules.md 或 detective/规划.md")
    private String path;

    @JsonPropertyDescription("最大返回行数")
    private Integer maxLines;

    public DocRequest() {
    }

    public DocRequest(String path, Integer maxLines) {
        this.path = path;
        this.maxLines = maxLines;
    }

    public String path() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer maxLines() {
        return maxLines;
    }

    public void setMaxLines(Integer maxLines) {
        this.maxLines = maxLines;
    }
}
