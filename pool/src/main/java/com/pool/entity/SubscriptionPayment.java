package com.pool.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscription_payments")
@Getter @Setter
public class SubscriptionPayment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pool_id")
    private Long poolId;

    private BigDecimal amount;
    private int months = 1;

    @CreationTimestamp
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
}