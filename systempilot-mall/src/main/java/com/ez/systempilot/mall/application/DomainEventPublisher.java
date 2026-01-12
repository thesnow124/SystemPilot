package com.ez.systempilot.mall.application;

import com.ez.systempilot.mall.domain.event.DomainEvent;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
