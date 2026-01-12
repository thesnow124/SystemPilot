package com.ez.systempilot.mall.interfaces.rest;

import java.math.BigDecimal;

import com.ez.systempilot.mall.application.command.PlaceOrderCommand;
import com.ez.systempilot.mall.application.service.OrderApplicationService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderApplicationService orderApplicationService;

    public OrderController(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> place(@RequestBody @Validated PlaceOrderRequest request) {
        var result = orderApplicationService.placeOrder(
                new PlaceOrderCommand(request.userId, request.skuId, request.quantity, request.amount));
        return ResponseEntity.ok(new OrderResponse(result.orderId(), result.status(), result.remainingBalance(),
                result.remainingStock()));
    }

    public record PlaceOrderRequest(
            @NotNull @Min(1) Long userId,
            @NotNull @Min(1) Long skuId,
            @NotNull @Min(1) Integer quantity,
            @NotNull BigDecimal amount) {
    }

    public record OrderResponse(Long orderId, String status, BigDecimal remainingBalance, Integer remainingStock) {
    }
}
