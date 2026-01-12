package com.ez.systempilot.detective.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record SqlQuery(@JsonPropertyDescription("必须以 SELECT 开头的只读 SQL") String sql) {
}
