package com.pool.service;

import com.pool.dto.Admin;
import com.pool.entity.*;
import com.pool.exception.ConflictException;
import com.pool.exception.NotFoundException;
import com.pool.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AdminService {

    private final AppUserRepository users;
    private final PoolRepository pools;
    private final SubscriptionPaymentRepository payments;
    private final PasswordEncoder encoder;

    public AdminService(AppUserRepository users, PoolRepository pools,
                        SubscriptionPaymentRepository payments, PasswordEncoder encoder) {
        this.users = users;
        this.pools = pools;
        this.payments = payments;
        this.encoder = encoder;
    }

    public List<Admin.Row> list() {
        return users.findByRole(AppUser.Role.POOL_ADMIN).stream().map(u -> {
            Pool p = pools.findById(u.getPoolId()).orElseThrow();
            return new Admin.Row(u.getId(), p.getId(), p.getName(), u.getDisplayName(),
                    u.getUsername(), u.isEnabled(), p.getPaidUntil());
        }).toList();
    }

    public void create(Admin.Create request) {
        if (users.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }
        // Reuses the pool if the name exists, such as "Main Pool"
        Pool pool = pools.findByName(request.poolName().trim()).orElseGet(() -> {
            Pool p = new Pool();
            p.setName(request.poolName().trim());
            return pools.save(p);
        });
        AppUser u = new AppUser();
        u.setPoolId(pool.getId());
        u.setUsername(request.username());
        u.setDisplayName(request.displayName().trim());
        u.setRole(AppUser.Role.POOL_ADMIN);
        u.setEnabled(true);
        u.setMustChangePassword(true);
        u.setPasswordHash(encoder.encode(request.password()));
        users.save(u);
    }

    public void setEnabled(Long userId, boolean enabled) {
        poolAdmin(userId).setEnabled(enabled);
    }

    public void resetPassword(Long userId, String password) {
        AppUser u = poolAdmin(userId);
        u.setPasswordHash(encoder.encode(password));
        u.setMustChangePassword(true);
    }

    public void addMonth(Long poolId, Admin.Payment request) {
        Pool pool = pools.findById(poolId)
                .orElseThrow(() -> new NotFoundException("Pool not found"));
        LocalDate today = LocalDate.now();
        LocalDate from = pool.getPaidUntil() == null || pool.getPaidUntil().isBefore(today)
                ? today : pool.getPaidUntil();
        pool.setPaidUntil(from.plusMonths(1));

        SubscriptionPayment payment = new SubscriptionPayment();
        payment.setPoolId(poolId);
        payment.setAmount(request.amount());
        payments.save(payment);
    }

    // The super admin account can't be changed from this page
    private AppUser poolAdmin(Long id) {
        return users.findById(id)
                .filter(u -> u.getRole() == AppUser.Role.POOL_ADMIN)
                .orElseThrow(() -> new NotFoundException("Pool admin not found"));
    }
}