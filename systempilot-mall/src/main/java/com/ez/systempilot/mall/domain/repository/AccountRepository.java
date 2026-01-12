package com.ez.systempilot.mall.domain.repository;

import java.math.BigDecimal;

public interface AccountRepository {

    BigDecimal balanceOf(Long userId);

    boolean debit(Long userId, BigDecimal amount);
}
