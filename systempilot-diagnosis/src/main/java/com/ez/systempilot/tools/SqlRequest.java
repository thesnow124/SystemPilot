package com.ez.systempilot.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("SqlRequest")
public record SqlRequest(@JsonPropertyDescription("必须以 SELECT 开头的只读 SQL") String sql) {
}
