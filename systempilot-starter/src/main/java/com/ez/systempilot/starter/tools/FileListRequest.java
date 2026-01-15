package com.ez.systempilot.starter.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class FileListRequest {

    @JsonPropertyDescription("起始偏移，从0开始")
    private Integer offset;

    @JsonPropertyDescription("最大数量")
    private Integer limit;

    @JsonPropertyDescription("是否包含测试目录")
    private Boolean includeTests;

    public FileListRequest() {
    }

    public FileListRequest(Integer offset, Integer limit, Boolean includeTests) {
        this.offset = offset;
        this.limit = limit;
        this.includeTests = includeTests;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Boolean getIncludeTests() {
        return includeTests;
    }

    public void setIncludeTests(Boolean includeTests) {
        this.includeTests = includeTests;
    }
}
