package com.pool.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record DashboardResponse(
        long visitsToday, long activeMemberships,
        Map<String, Long> dailyVisits, Map<String, Long> peakHours,
        List<CheckIn> recent) {

    public record CheckIn(String memberName, LocalDateTime time) {
    }
}