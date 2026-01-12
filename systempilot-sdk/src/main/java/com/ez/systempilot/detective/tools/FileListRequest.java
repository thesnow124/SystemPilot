package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record FileListRequest(
        @JsonPropertyDescription("起始偏移，从0开始") Integer offset,
        @JsonPropertyDescription("最大数量") Integer limit,
        @JsonPropertyDescription("是否包含测试目录") Boolean includeTests) {
}
