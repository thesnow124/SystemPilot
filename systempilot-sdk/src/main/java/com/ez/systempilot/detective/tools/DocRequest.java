package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record DocRequest(
        @JsonPropertyDescription("相对 doc/ 或 README 路径，例如 rules.md 或 detective/规划.md") String path,
        @JsonPropertyDescription("最大返回行数") Integer maxLines) {
}
