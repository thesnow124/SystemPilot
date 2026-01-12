package com.ez.systempilot.mall.infra.repository;

import java.math.BigDecimal;

import com.ez.systempilot.mall.domain.repository.AccountRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAccountRepository implements AccountRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public BigDecimal balanceOf(Long userId) {
        return jdbcTemplate.query(
                "SELECT balance FROM account_balance WHERE user_id = ?",
                ps -> ps.setLong(1, userId),
                rs -> rs.next() ? rs.getBigDecimal(1) : null);
    }

    @Override
    public boolean debit(Long userId, BigDecimal amount) {
        int updated = jdbcTemplate.update(
                "UPDATE account_balance SET balance = balance - ? WHERE user_id = ? AND balance >= ?",
                amount, userId, amount);
        return updated == 1;
    }
}
