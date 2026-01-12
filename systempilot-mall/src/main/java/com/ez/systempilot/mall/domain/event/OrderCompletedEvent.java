package com.ez.systempilot.mall.domain.event;

public record OrderCompletedEvent(Long orderId) implements DomainEvent {
}
