package com.pool.service;

import com.pool.dto.SubscriptionStatus;
import com.pool.repository.PoolRepository;
import com.pool.security.CurrentPool;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class SubscriptionService {

    private static final int GRACE_DAYS = 7;

    private final PoolRepository pools;
    private final CurrentPool currentPool;

    public SubscriptionService(PoolRepository pools, CurrentPool currentPool) {
        this.pools = pools;
        this.currentPool = currentPool;
    }

    public SubscriptionStatus status() {
        LocalDate paidUntil = pools.findById(currentPool.id()).orElseThrow().getPaidUntil();
        if (paidUntil == null) {
            return new SubscriptionStatus(null, null, true);
        }
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), paidUntil);
        return new SubscriptionStatus(paidUntil, daysLeft, daysLeft < -GRACE_DAYS);
    }
}