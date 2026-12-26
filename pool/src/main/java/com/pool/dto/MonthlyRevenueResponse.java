package com.pool.dto;

import java.math.BigDecimal;

public record MonthlyRevenueResponse(int month, long paymentCount, BigDecimal total) {
}