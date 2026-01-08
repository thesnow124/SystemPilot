package com.ez.systempilot.order;

import java.math.BigDecimal;

public record OrderResponse(String code, String msg, BigDecimal remainingBalance) {
}
