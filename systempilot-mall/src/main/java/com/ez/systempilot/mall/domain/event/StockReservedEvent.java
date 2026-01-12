package com.ez.systempilot.mall.domain.event;

public record StockReservedEvent(Long orderId, Long skuId, int reservedQty, int remainingStock)
        implements DomainEvent {
}
