package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class CodeSearchRequest {

    @JsonPropertyDescription("搜索关键词，大小写不敏感")
    private String keyword;

    @JsonPropertyDescription("最大文件数")
    private Integer maxFiles;

    @JsonPropertyDescription("每个文件最大命中行数")
    private Integer maxMatchesPerFile;

    @JsonPropertyDescription("是否包含测试目录")
    private Boolean includeTests;

    public CodeSearchRequest() {
    }

    public CodeSearchRequest(String keyword, Integer maxFiles, Integer maxMatchesPerFile, Boolean includeTests) {
        this.keyword = keyword;
        this.maxFiles = normalize(maxFiles);
        this.maxMatchesPerFile = normalize(maxMatchesPerFile);
        this.includeTests = includeTests;
    }

    private Integer normalize(Integer value) {
        if (value == null || value < 1) {
            return null;
        }
        return value;
    }

    public String keyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer maxFiles() {
        return maxFiles;
    }

    public void setMaxFiles(Integer maxFiles) {
        this.maxFiles = normalize(maxFiles);
    }

    public Integer maxMatchesPerFile() {
        return maxMatchesPerFile;
    }

    public void setMaxMatchesPerFile(Integer maxMatchesPerFile) {
        this.maxMatchesPerFile = normalize(maxMatchesPerFile);
    }

    public Boolean includeTests() {
        return includeTests;
    }

    public void setIncludeTests(Boolean includeTests) {
        this.includeTests = includeTests;
    }
}
