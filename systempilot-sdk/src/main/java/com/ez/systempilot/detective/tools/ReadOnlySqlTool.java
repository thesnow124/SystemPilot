package com.ez.systempilot.detective.tools;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ReadOnlySqlTool {

    private static final Logger log = LoggerFactory.getLogger(ReadOnlySqlTool.class);
    private static final Pattern SELECT_PATTERN = Pattern.compile("^\\s*select\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern LIMIT_PATTERN = Pattern.compile("\\blimit\\b", Pattern.CASE_INSENSITIVE);

    private final JdbcTemplate jdbcTemplate;
    private final int defaultLimit;

    public ReadOnlySqlTool(JdbcTemplate jdbcTemplate, @Value("${systempilot.detective.sql.default-limit:10}") int defaultLimit) {
        this.jdbcTemplate = jdbcTemplate;
        this.defaultLimit = defaultLimit;
    }

    public List<Map<String, Object>> query(SqlQuery request) {
        if (request == null || !StringUtils.hasText(request.sql())) {
            throw new IllegalArgumentException("SQL must not be blank");
        }
        String sql = request.sql().trim();
        if (!SELECT_PATTERN.matcher(sql).find()) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }
        String sqlToRun = ensureLimit(sql);
        log.info("执行只读SQL: {}", sqlToRun);
        return jdbcTemplate.queryForList(sqlToRun);
    }

    private String ensureLimit(String sql) {
        boolean hasLimit = LIMIT_PATTERN.matcher(sql.toLowerCase(Locale.ROOT)).find();
        if (hasLimit) {
            return sql;
        }
        String withoutSemi = sql.replaceAll(";+\\s*$", "").trim();
        return withoutSemi + " LIMIT " + defaultLimit;
    }
}
