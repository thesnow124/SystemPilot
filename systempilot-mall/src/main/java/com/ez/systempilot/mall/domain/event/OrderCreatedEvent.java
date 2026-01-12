package com.ez.systempilot.mall.domain.event;

import java.math.BigDecimal;

public record OrderCreatedEvent(Long orderId, Long userId, Long skuId, int quantity, BigDecimal amount)
        implements DomainEvent {
}
