package com.ez.systempilot.tools;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class QueryDatabaseToolTest {

    private static final ThreadLocal<String> dbNameHolder = new ThreadLocal<>();

    @Autowired
    private QueryDatabaseTool queryDatabaseTool;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        String dbName = "systempilot-query-" + UUID.randomUUID();
        dbNameHolder.set(dbName);
        registry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=0;DB_CLOSE_ON_EXIT=TRUE");
        registry.add("spring.sql.init.mode", () -> "never");
    }

    @BeforeEach
    void setupData() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS t_items");
        jdbcTemplate.execute("CREATE TABLE t_items(id INT PRIMARY KEY, name VARCHAR(32))");
        for (int i = 1; i <= 15; i++) {
            jdbcTemplate.update("INSERT INTO t_items(id, name) VALUES (?, ?)", i, "item-" + i);
        }
    }

    @Test
    void shouldAppendLimitWhenMissing() {
        var result = queryDatabaseTool.queryDatabase(new SqlRequest("select * from t_items order by id"));
        assertThat(result).hasSize(10);
        assertThat(result.getFirst().get("ID")).isEqualTo(1);
    }

    @Test
    void shouldRespectExistingLimit() {
        var result = queryDatabaseTool.queryDatabase(new SqlRequest("select * from t_items order by id limit 5"));
        assertThat(result).hasSize(5);
    }

    @Test
    void shouldRejectNonSelect() {
        assertThatThrownBy(() -> queryDatabaseTool.queryDatabase(new SqlRequest("UPDATE t_items SET name='x'")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only SELECT");
    }
}
