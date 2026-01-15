package com.ez.systempilot.starter.tools;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public class SqlQuery {

    @JsonPropertyDescription("必须以 SELECT 开头的只读 SQL")
    private String sql;

    public SqlQuery() {
    }

    public SqlQuery(String sql) {
        this.sql = sql;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }
}
