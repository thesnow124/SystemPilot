package com.ez.systempilot.mall.infra.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

import com.ez.systempilot.mall.domain.model.Order;
import com.ez.systempilot.mall.domain.model.OrderStatus;
import com.ez.systempilot.mall.domain.repository.OrderRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Order save(Order order) {
        String sql = "INSERT INTO orders(user_id, sku_id, quantity, amount, status) VALUES (?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, order.getUserId());
            ps.setLong(2, order.getSkuId());
            ps.setInt(3, order.getQuantity());
            ps.setBigDecimal(4, order.getAmount());
            ps.setString(5, order.getStatus().name());
            return ps;
        }, keyHolder);
        // H2 会在返回键中包含多个列（如 ID、CREATED_AT），优先取 ID，没有则取首个键值
        var keys = keyHolder.getKeys();
        if (keys != null && keys.containsKey("ID")) {
            order.setId(((Number) keys.get("ID")).longValue());
        } else if (keys != null && !keys.isEmpty()) {
            Object first = keys.values().iterator().next();
            if (first instanceof Number n) {
                order.setId(n.longValue());
            }
        } else if (keyHolder.getKey() != null) {
            order.setId(keyHolder.getKey().longValue());
        }
        return order;
    }

    @Override
    public void updateStatus(Long orderId, OrderStatus status, String remark) {
        jdbcTemplate.update("UPDATE orders SET status = ?, remark = ? WHERE id = ?", status.name(), remark, orderId);
    }
}
