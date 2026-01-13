package com.ez.systempilot.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("SqlRequest")
public class SqlRequest {

    @JsonPropertyDescription("必须以 SELECT 开头的只读 SQL")
    private String sql;

    public SqlRequest() {
    }

    public SqlRequest(String sql) {
        this.sql = sql;
    }

    public String sql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }
}
