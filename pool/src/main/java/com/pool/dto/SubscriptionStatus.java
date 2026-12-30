package com.pool.dto;

import java.time.LocalDate;

public record SubscriptionStatus(LocalDate paidUntil, Long daysLeft, boolean readOnly) {
}