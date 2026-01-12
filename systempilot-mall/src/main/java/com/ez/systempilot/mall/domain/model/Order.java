package com.ez.systempilot.mall.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Order {

    private Long id;
    private Long userId;
    private Long skuId;
    private int quantity;
    private BigDecimal amount;
    private OrderStatus status;
    private String remark;

    private Order(Long userId, Long skuId, int quantity, BigDecimal amount) {
        this.userId = userId;
        this.skuId = skuId;
        this.quantity = quantity;
        this.amount = amount;
        this.status = OrderStatus.CREATED;
    }

    public static Order create(Long userId, Long skuId, int quantity, BigDecimal amount) {
        if (userId == null || userId <= 0 || skuId == null || skuId <= 0 || quantity <= 0
                || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Order fields are invalid");
        }
        return new Order(userId, skuId, quantity, amount);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getRemark() {
        return remark;
    }

    public void markPaid() {
        this.status = OrderStatus.PAID;
    }

    public void markFailed(String remark) {
        this.status = OrderStatus.FAILED;
        this.remark = remark;
    }

    public void markCancelled(String remark) {
        this.status = OrderStatus.CANCELLED;
        this.remark = remark;
    }

    public void markCompleted() {
        this.status = OrderStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return "Order{" + "id=" + id + ", userId=" + userId + ", skuId=" + skuId + ", quantity=" + quantity
                + ", amount=" + amount + ", status=" + status + ", remark='" + remark + '\'' + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
