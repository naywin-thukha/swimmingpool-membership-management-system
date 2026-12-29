package com.pool.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "pools")
@Getter @Setter
public class Pool {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private boolean active = true;

    @Column(name = "paid_until")
    private LocalDate paidUntil;

    @Column(name = "device_key_hash")
    private String deviceKeyHash;
}