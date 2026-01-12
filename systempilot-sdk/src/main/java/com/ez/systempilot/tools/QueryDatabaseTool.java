package com.ez.systempilot.tools;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.dao.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class QueryDatabaseTool {

    // 只允许执行 SELECT，并自动追加 LIMIT
    private static final Logger log = LoggerFactory.getLogger(QueryDatabaseTool.class);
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
        // 自动补充 LIMIT，避免一次性返回过多数据
        String sqlToRun = ensureLimit(trimmed);
        log.info("执行只读SQL: sql='{}'", sqlToRun);
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sqlToRun);
            log.info("SQL执行完成: rows={}, columns={}", rows.size(),
                    rows.isEmpty() ? 0 : rows.getFirst().keySet().size());
            return rows;
        } catch (DataAccessException e) {
            // 捕获无效表/字段等语法错误，避免抛出到上层影响诊断流程
            throw new IllegalArgumentException("SQL execution failed: " + e.getMostSpecificCause().getMessage(), e);
        }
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
