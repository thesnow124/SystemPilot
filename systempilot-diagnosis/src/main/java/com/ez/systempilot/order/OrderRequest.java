package com.ez.systempilot.order;

import java.math.BigDecimal;

public record OrderRequest(Long userId, BigDecimal amount) {
}
