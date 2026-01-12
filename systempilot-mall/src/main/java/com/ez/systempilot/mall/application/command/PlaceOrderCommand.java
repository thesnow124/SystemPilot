package com.ez.systempilot.mall.application.command;

import java.math.BigDecimal;

public record PlaceOrderCommand(Long userId, Long skuId, Integer quantity, BigDecimal amount) {
}
