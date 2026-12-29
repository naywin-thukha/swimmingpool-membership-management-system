package com.pool.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "app_users")
@Getter @Setter
public class AppUser {

    public enum Role { SUPER_ADMIN, POOL_ADMIN }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "display_name")
    private String displayName;

    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean enabled;
    private boolean locked;

    @Column(name = "must_change_password")
    private boolean mustChangePassword;

    @Column(name = "pool_id")
    private Long poolId;
}