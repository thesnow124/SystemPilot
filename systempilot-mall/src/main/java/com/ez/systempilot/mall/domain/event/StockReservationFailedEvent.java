package com.ez.systempilot.mall.domain.event;

public record StockReservationFailedEvent(Long orderId, Long skuId, String reason) implements DomainEvent {
}
