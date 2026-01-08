package com.ez.systempilot.tools;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class QueryDatabaseTool {

    private static final Pattern SELECT_PATTERN = Pattern.compile("^\\s*select\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LIMIT_PATTERN = Pattern.compile("\\blimit\\b", Pattern.CASE_INSENSITIVE);

    private final JdbcTemplate jdbcTemplate;
    private final int defaultLimit;

    public QueryDatabaseTool(JdbcTemplate jdbcTemplate, @Value("${systempilot.sql.default-limit:10}") int defaultLimit) {
        this.jdbcTemplate = jdbcTemplate;
        this.defaultLimit = defaultLimit;
    }

    public List<Map<String, Object>> queryDatabase(SqlRequest request) {
        if (request == null || !StringUtils.hasText(request.sql())) {
            throw new IllegalArgumentException("SQL must not be blank");
        }
        String trimmed = request.sql().trim();
        if (!SELECT_PATTERN.matcher(trimmed).find()) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }
        String sqlToRun = ensureLimit(trimmed);
        return jdbcTemplate.queryForList(sqlToRun);
    }

    private String ensureLimit(String sql) {
        String normalized = sql.toLowerCase(Locale.ROOT);
        boolean hasLimit = LIMIT_PATTERN.matcher(normalized).find();
        if (hasLimit) {
            return sql;
        }
        String withoutTrailingSemicolon = sql.replaceAll(";+\\s*$", "").trim();
        return withoutTrailingSemicolon + " LIMIT " + defaultLimit;
    }
}
