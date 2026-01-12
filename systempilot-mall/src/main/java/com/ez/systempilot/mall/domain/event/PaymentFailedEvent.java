package com.ez.systempilot.mall.domain.event;

import java.math.BigDecimal;

public record PaymentFailedEvent(Long orderId, Long userId, BigDecimal amount, String reason)
        implements DomainEvent {
}
