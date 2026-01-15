package com.ez.systempilot.starter.tools;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

public class ReadonlySqlTool {

    private static final Logger log = LoggerFactory.getLogger(ReadonlySqlTool.class);
    private static final Pattern SELECT_PATTERN = Pattern.compile("^\\s*select\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LIMIT_PATTERN = Pattern.compile("\\blimit\\b", Pattern.CASE_INSENSITIVE);

    private final JdbcTemplate jdbcTemplate;
    private final int defaultLimit;
    private final int maxLimit;

    public ReadonlySqlTool(JdbcTemplate jdbcTemplate, int defaultLimit, int maxLimit) {
        this.jdbcTemplate = jdbcTemplate;
        this.defaultLimit = defaultLimit;
        this.maxLimit = maxLimit;
    }

    public List<Map<String, Object>> query(SqlQuery request) {
        if (request == null || !StringUtils.hasText(request.getSql())) {
            throw new IllegalArgumentException("SQL must not be blank");
        }
        String sql = request.getSql().trim();
        if (!SELECT_PATTERN.matcher(sql).find()) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }
        String sqlToRun = ensureLimit(sql);
        log.info("执行只读 SQL: {}", sqlToRun);
        return jdbcTemplate.queryForList(sqlToRun);
    }

    private String ensureLimit(String sql) {
        String normalized = sql.toLowerCase(Locale.ROOT);
        if (LIMIT_PATTERN.matcher(normalized).find()) {
            return sql;
        }
        String cleaned = sql.replaceAll(";+\\s*$", "").trim();
        int limit = Math.max(1, Math.min(defaultLimit, maxLimit));
        return cleaned + " LIMIT " + limit;
    }
}
