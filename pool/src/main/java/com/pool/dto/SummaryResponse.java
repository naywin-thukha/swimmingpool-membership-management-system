package com.pool.dto;

import java.math.BigDecimal;
import java.util.Map;

public record SummaryResponse(
        String month, BigDecimal totalRevenue, Map<String, BigDecimal> revenueByMethod,
        long newMemberships, long renewals, long visits) {
}