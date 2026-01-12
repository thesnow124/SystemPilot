package com.ez.systempilot.mall.domain.service;

import java.math.BigDecimal;
import java.util.Set;

import org.springframework.stereotype.Service;

/**
 * 简单风控：大额、黑名单用户会被拒绝。
 */
@Service
public class RiskService {

    private static final Set<Long> BLACKLIST = Set.of(999L, 1009L);
    private static final BigDecimal SINGLE_LIMIT = new BigDecimal("500.00");

    public void assertAllowed(Long userId, BigDecimal amount) {
        if (BLACKLIST.contains(userId)) {
            throw new com.ez.systempilot.mall.common.BusinessException("RISK_DENIED", "用户命中黑名单");
        }
        if (amount.compareTo(SINGLE_LIMIT) > 0) {
            throw new com.ez.systempilot.mall.common.BusinessException("RISK_DENIED", "单笔金额超限");
        }
    }
}
