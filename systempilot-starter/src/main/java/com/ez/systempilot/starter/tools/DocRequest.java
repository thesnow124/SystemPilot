package com.ez.systempilot.starter.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class DocRequest {

    @JsonPropertyDescription("相对 doc/ 或 README 路径")
    private String path;

    @JsonPropertyDescription("最大返回行数")
    private Integer maxLines;

    public DocRequest() {
    }

    public DocRequest(String path, Integer maxLines) {
        this.path = path;
        this.maxLines = maxLines;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getMaxLines() {
        return maxLines;
    }

    public void setMaxLines(Integer maxLines) {
        this.maxLines = maxLines;
    }
}
