package com.ez.systempilot.mall.infra.repository;

import com.ez.systempilot.mall.domain.repository.InventoryRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcInventoryRepository implements InventoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcInventoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int stockOf(Long skuId) {
        Integer stock = jdbcTemplate.query(
                "SELECT stock FROM inventory WHERE sku_id = ?",
                ps -> ps.setLong(1, skuId),
                rs -> rs.next() ? rs.getInt(1) : null);
        return stock == null ? 0 : stock;
    }

    @Override
    public boolean reserve(Long skuId, int quantity) {
        int updated = jdbcTemplate.update(
                "UPDATE inventory SET stock = stock - ? WHERE sku_id = ? AND stock >= ?",
                quantity, skuId, quantity);
        return updated == 1;
    }
}
