package com.ez.systempilot.mall.infra.repository;

import com.ez.systempilot.mall.domain.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean exists(Long userId) {
        Integer count = jdbcTemplate.query(
                "SELECT COUNT(1) FROM users WHERE id = ?",
                ps -> ps.setLong(1, userId),
                rs -> rs.next() ? rs.getInt(1) : 0);
        return count != null && count > 0;
    }
}
