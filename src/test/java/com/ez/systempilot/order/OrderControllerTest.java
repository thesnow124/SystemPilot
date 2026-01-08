package com.ez.systempilot.order;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

    private static final ThreadLocal<String> dbNameHolder = new ThreadLocal<>();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        String dbName = "systempilot-order-" + UUID.randomUUID();
        dbNameHolder.set(dbName);
        registry.add("spring.datasource.url",
                () -> "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DB_CLOSE_DELAY=0;DB_CLOSE_ON_EXIT=TRUE");
        registry.add("systempilot.ai.force-fallback", () -> "true");
    }

    @BeforeEach
    void resetData() {
        // schema.sql/data.sql already initialized; ensure known balances for assertions
        jdbcTemplate.update("UPDATE account_balance SET balance = ? WHERE user_id = ?", new BigDecimal("50.00"), 1001L);
        jdbcTemplate.update("UPDATE account_balance SET balance = ? WHERE user_id = ?", new BigDecimal("200.00"), 1002L);
    }

    @AfterEach
    void clearThreadLocal() {
        dbNameHolder.remove();
    }

    @Test
    void shouldCreateOrderWhenBalanceSufficient() throws Exception {
        mockMvc.perform(post("/orders/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1002,\"amount\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.remainingBalance").value(100));
    }

    @Test
    void shouldFailWhenBalanceInsufficient() throws Exception {
        mockMvc.perform(post("/orders/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1001,\"amount\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BALANCE_NOT_ENOUGH"))
                .andExpect(jsonPath("$.msg").value(containsString("余额不足")));
    }
}
