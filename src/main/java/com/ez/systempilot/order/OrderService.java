package com.ez.systempilot.order;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final String CODE_BALANCE_NOT_ENOUGH = "BALANCE_NOT_ENOUGH";
    private static final String CODE_USER_NOT_FOUND = "USER_NOT_FOUND";
    private static final String CODE_INVALID_REQUEST = "INVALID_REQUEST";

    private final JdbcTemplate jdbcTemplate;

    public OrderService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        validate(request);
        BigDecimal balance = jdbcTemplate.query(
                "SELECT balance FROM account_balance WHERE user_id = ?",
                ps -> ps.setLong(1, request.userId()),
                rs -> rs.next() ? rs.getBigDecimal(1) : null);

        if (balance == null) {
            throw new BusinessException(CODE_USER_NOT_FOUND, "用户不存在: " + request.userId());
        }

        if (balance.compareTo(request.amount()) < 0) {
            throw new BusinessException(CODE_BALANCE_NOT_ENOUGH,
                    "余额不足，当前余额 " + balance + "，请求金额 " + request.amount());
        }

        BigDecimal remaining = balance.subtract(request.amount());
        jdbcTemplate.update("UPDATE account_balance SET balance = ? WHERE user_id = ?", remaining, request.userId());
        return new OrderResponse("SUCCESS", "下单成功", remaining);
    }

    private void validate(OrderRequest request) {
        if (request == null || request.userId() == null || request.amount() == null) {
            throw new BusinessException(CODE_INVALID_REQUEST, "userId 和 amount 不能为空");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(CODE_INVALID_REQUEST, "amount 必须大于 0");
        }
        if (Objects.isNull(request.userId()) || request.userId() <= 0) {
            throw new BusinessException(CODE_INVALID_REQUEST, "userId 必须大于 0");
        }
    }
}
