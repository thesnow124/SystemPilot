package com.ez.systempilot.mall.domain.event;

import java.math.BigDecimal;

public record PaymentDebitedEvent(Long orderId, Long userId, BigDecimal amount, BigDecimal remainingBalance)
        implements DomainEvent {
}
