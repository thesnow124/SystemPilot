package com.ez.systempilot.mall.domain.repository;

import com.ez.systempilot.mall.domain.model.Order;
import com.ez.systempilot.mall.domain.model.OrderStatus;

public interface OrderRepository {

    Order save(Order order);

    void updateStatus(Long orderId, OrderStatus status, String remark);
}
