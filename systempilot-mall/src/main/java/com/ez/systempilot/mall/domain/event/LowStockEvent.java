package com.ez.systempilot.mall.domain.event;

public record LowStockEvent(Long skuId, int remainingStock) implements DomainEvent {
}
