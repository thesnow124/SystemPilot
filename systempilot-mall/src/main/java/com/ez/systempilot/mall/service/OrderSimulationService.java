package com.ez.systempilot.mall.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 构造一个稍微复杂的失败用例，涵盖多次 SQL 查询和业务校验，
 * 便于 AI 诊断通过工具读取代码与数据库状态。
 */
@Service
public class OrderSimulationService {

    private static final Logger log = LoggerFactory.getLogger(OrderSimulationService.class);

    private final JdbcTemplate jdbcTemplate;

    public OrderSimulationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 模拟下单流程：查询余额与库存 -> 校验 ->（可选）扣减 -> 故意抛错。
     * 事务保证异常后不落库。
     */
    @Transactional(rollbackFor = Exception.class)
    public void simulateCheckoutFailure() {
        Long userId = 1002L; // 余额充足的用户
        Long skuId = 2001L;  // 库存仅 1
        int quantity = 2;    // 故意超出库存
        BigDecimal price = new BigDecimal("120.00");
        String traceId = UUID.randomUUID().toString();

        log.info("模拟下单开始 traceId={}, userId={}, skuId={}, qty={}", traceId, userId, skuId, quantity);

        BigDecimal balance = queryDecimal("select balance from account_balance where user_id = ?", userId);
        Integer stock = queryInt("select stock from inventory where sku_id = ?", skuId);

        BigDecimal cost = price.multiply(BigDecimal.valueOf(quantity));
        log.info("校验账户与库存 traceId={}, balance={}, cost={}, stock={}", traceId, balance, cost, stock);

        if (balance == null) {
            throw new IllegalStateException("账户不存在: userId=" + userId + ", traceId=" + traceId);
        }
        if (stock == null) {
            throw new IllegalStateException("库存不存在: skuId=" + skuId + ", traceId=" + traceId);
        }
        if (balance.compareTo(cost) < 0) {
            throw new IllegalStateException("余额不足: userId=" + userId + ", balance=" + balance + ", need=" + cost
                    + ", traceId=" + traceId);
        }
        if (stock < quantity) {
            throw new IllegalStateException("库存不足: skuId=" + skuId + ", stock=" + stock + ", need=" + quantity
                    + ", traceId=" + traceId);
        }

        int updatedStock = jdbcTemplate.update(
                "update inventory set stock = stock - ? where sku_id = ? and stock >= ?",
                quantity, skuId, quantity);
        if (updatedStock != 1) {
            throw new IllegalStateException("扣减库存失败: skuId=" + skuId + ", traceId=" + traceId);
        }

        int updatedBalance = jdbcTemplate.update(
                "update account_balance set balance = balance - ? where user_id = ? and balance >= ?",
                cost, userId, cost);
        if (updatedBalance != 1) {
            throw new IllegalStateException("扣减余额失败: userId=" + userId + ", traceId=" + traceId);
        }

        jdbcTemplate.update(
                "insert into orders(user_id, sku_id, quantity, amount, status, remark) values (?,?,?,?,?,?)",
                userId, skuId, quantity, cost, "PENDING", "traceId=" + traceId);

        // 故意在成功写入后抛出异常，触发回滚并留出丰富上下文供诊断
        throw new IllegalStateException("模拟下单后故意失败以触发 AI 诊断, traceId=" + traceId);
    }

    private BigDecimal queryDecimal(String sql, Object... args) {
        try {
            return jdbcTemplate.queryForObject(sql, BigDecimal.class, args);
        } catch (Exception e) {
            log.warn("查询 decimal 失败: sql={}, err={}", sql, e.getMessage());
            return null;
        }
    }

    private Integer queryInt(String sql, Object... args) {
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, args);
        } catch (Exception e) {
            log.warn("查询 int 失败: sql={}, err={}", sql, e.getMessage());
            return null;
        }
    }
}
