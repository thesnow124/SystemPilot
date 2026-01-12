package com.ez.systempilot.mall.application.service;

import java.math.BigDecimal;
import java.util.Objects;

import com.ez.systempilot.mall.application.DomainEventPublisher;
import com.ez.systempilot.mall.application.command.PlaceOrderCommand;
import com.ez.systempilot.mall.common.BusinessException;
import com.ez.systempilot.mall.domain.event.LowStockEvent;
import com.ez.systempilot.mall.domain.event.OrderCompletedEvent;
import com.ez.systempilot.mall.domain.event.OrderCreatedEvent;
import com.ez.systempilot.mall.domain.event.PaymentDebitedEvent;
import com.ez.systempilot.mall.domain.event.PaymentFailedEvent;
import com.ez.systempilot.mall.domain.event.StockReservationFailedEvent;
import com.ez.systempilot.mall.domain.event.StockReservedEvent;
import com.ez.systempilot.mall.domain.model.Order;
import com.ez.systempilot.mall.domain.model.OrderStatus;
import com.ez.systempilot.mall.domain.repository.AccountRepository;
import com.ez.systempilot.mall.domain.repository.InventoryRepository;
import com.ez.systempilot.mall.domain.repository.OrderRepository;
import com.ez.systempilot.mall.domain.repository.UserRepository;
import com.ez.systempilot.mall.domain.service.RiskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderApplicationService {

    private static final Logger log = LoggerFactory.getLogger(OrderApplicationService.class);

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderRepository orderRepository;
    private final RiskService riskService;
    private final DomainEventPublisher eventPublisher;

    public OrderApplicationService(UserRepository userRepository, AccountRepository accountRepository,
            InventoryRepository inventoryRepository, OrderRepository orderRepository, RiskService riskService,
            DomainEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.inventoryRepository = inventoryRepository;
        this.orderRepository = orderRepository;
        this.riskService = riskService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PlaceOrderResult placeOrder(PlaceOrderCommand cmd) {
        validate(cmd);
        if (!userRepository.exists(cmd.userId())) {
            throw new BusinessException("USER_NOT_FOUND", "用户不存在: " + cmd.userId());
        }
        riskService.assertAllowed(cmd.userId(), cmd.amount());

        Order order = Order.create(cmd.userId(), cmd.skuId(), cmd.quantity(), cmd.amount());
        order = orderRepository.save(order);
        eventPublisher.publish(new OrderCreatedEvent(order.getId(), order.getUserId(), order.getSkuId(),
                order.getQuantity(), order.getAmount()));

        boolean reserved = inventoryRepository.reserve(order.getSkuId(), order.getQuantity());
        if (!reserved) {
            orderRepository.updateStatus(order.getId(), OrderStatus.FAILED, "库存不足");
            eventPublisher.publish(
                    new StockReservationFailedEvent(order.getId(), order.getSkuId(), "库存不足，无法预扣"));
            throw new BusinessException("STOCK_NOT_ENOUGH", "库存不足，当前库存 " + inventoryRepository.stockOf(order.getSkuId()));
        }
        int remainingStock = inventoryRepository.stockOf(order.getSkuId());
        eventPublisher.publish(new StockReservedEvent(order.getId(), order.getSkuId(), order.getQuantity(),
                remainingStock));
        if (remainingStock < 3) {
            eventPublisher.publish(new LowStockEvent(order.getSkuId(), remainingStock));
        }

        boolean debited = accountRepository.debit(order.getUserId(), order.getAmount());
        if (!debited) {
            orderRepository.updateStatus(order.getId(), OrderStatus.FAILED, "余额不足");
            eventPublisher.publish(new PaymentFailedEvent(order.getId(), order.getUserId(), order.getAmount(),
                    "余额不足"));
            throw new BusinessException("BALANCE_NOT_ENOUGH",
                    "余额不足，当前余额 " + safeBalance(order.getUserId()) + "，请求金额 " + order.getAmount());
        }
        BigDecimal remainingBalance = safeBalance(order.getUserId());
        eventPublisher.publish(
                new PaymentDebitedEvent(order.getId(), order.getUserId(), order.getAmount(), remainingBalance));

        orderRepository.updateStatus(order.getId(), OrderStatus.COMPLETED, null);
        eventPublisher.publish(new OrderCompletedEvent(order.getId()));

        log.info("下单完成: orderId={}, status={}", order.getId(), OrderStatus.COMPLETED);
        return new PlaceOrderResult(order.getId(), OrderStatus.COMPLETED.name(), remainingBalance, remainingStock);
    }

    private BigDecimal safeBalance(Long userId) {
        BigDecimal balance = accountRepository.balanceOf(userId);
        return balance == null ? BigDecimal.ZERO : balance;
    }

    private void validate(PlaceOrderCommand cmd) {
        if (cmd == null || cmd.userId() == null || cmd.skuId() == null || cmd.quantity() == null
                || cmd.amount() == null) {
            throw new BusinessException("INVALID_REQUEST", "请求参数缺失");
        }
        if (cmd.quantity() <= 0) {
            throw new BusinessException("INVALID_REQUEST", "quantity 必须大于 0");
        }
        if (cmd.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_REQUEST", "amount 必须大于 0");
        }
        if (Objects.isNull(cmd.userId()) || cmd.userId() <= 0) {
            throw new BusinessException("INVALID_REQUEST", "userId 必须大于 0");
        }
        if (Objects.isNull(cmd.skuId()) || cmd.skuId() <= 0) {
            throw new BusinessException("INVALID_REQUEST", "skuId 必须大于 0");
        }
    }

    public record PlaceOrderResult(Long orderId, String status, BigDecimal remainingBalance, Integer remainingStock) {
    }
}
