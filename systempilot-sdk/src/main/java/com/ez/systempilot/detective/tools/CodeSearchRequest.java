package com.ez.systempilot.detective.tools;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record CodeSearchRequest(
        @JsonPropertyDescription("搜索关键词，大小写不敏感") String keyword,
        @JsonPropertyDescription("最大文件数") Integer maxFiles,
        @JsonPropertyDescription("每个文件最大命中行数") Integer maxMatchesPerFile,
        @JsonPropertyDescription("是否包含测试目录") Boolean includeTests) {

    public CodeSearchRequest {
        if (maxFiles != null && maxFiles < 1) {
            maxFiles = null;
        }
        if (maxMatchesPerFile != null && maxMatchesPerFile < 1) {
            maxMatchesPerFile = null;
        }
    }
}
