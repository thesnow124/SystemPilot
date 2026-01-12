package com.ez.systempilot.mall.interfaces.event;

import com.ez.systempilot.mall.domain.event.LowStockEvent;
import com.ez.systempilot.mall.domain.event.OrderCompletedEvent;
import com.ez.systempilot.mall.domain.event.OrderCreatedEvent;
import com.ez.systempilot.mall.domain.event.PaymentDebitedEvent;
import com.ez.systempilot.mall.domain.event.PaymentFailedEvent;
import com.ez.systempilot.mall.domain.event.StockReservationFailedEvent;
import com.ez.systempilot.mall.domain.event.StockReservedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OrderEventHandlers {

    private static final Logger log = LoggerFactory.getLogger(OrderEventHandlers.class);

    @Async
    @EventListener
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("订单已创建: orderId={}, userId={}, skuId={}, qty={}, amount={}", event.orderId(), event.userId(),
                event.skuId(), event.quantity(), event.amount());
    }

    @Async
    @EventListener
    public void onStockReserved(StockReservedEvent event) {
        log.info("库存已预扣: orderId={}, skuId={}, reserved={}, remaining={}", event.orderId(), event.skuId(),
                event.reservedQty(), event.remainingStock());
    }

    @Async
    @EventListener
    public void onStockReserveFailed(StockReservationFailedEvent event) {
        log.warn("库存预扣失败: orderId={}, skuId={}, reason={}", event.orderId(), event.skuId(), event.reason());
    }

    @Async
    @EventListener
    public void onPaymentDebited(PaymentDebitedEvent event) {
        log.info("扣款成功: orderId={}, userId={}, amount={}, remaining={}", event.orderId(), event.userId(),
                event.amount(), event.remainingBalance());
    }

    @Async
    @EventListener
    public void onPaymentFailed(PaymentFailedEvent event) {
        log.warn("扣款失败: orderId={}, userId={}, amount={}, reason={}", event.orderId(), event.userId(),
                event.amount(), event.reason());
    }

    @Async
    @EventListener
    public void onLowStock(LowStockEvent event) {
        log.warn("库存低于阈值: skuId={}, remaining={}", event.skuId(), event.remainingStock());
    }

    @Async
    @EventListener
    public void onOrderCompleted(OrderCompletedEvent event) {
        log.info("订单已完成: orderId={}", event.orderId());
    }
}
