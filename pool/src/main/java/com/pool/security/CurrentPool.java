package com.pool.security;

import com.pool.entity.AppUser;
import com.pool.repository.AppUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentPool {

    private final AppUserRepository users;

    public CurrentPool(AppUserRepository users) {
        this.users = users;
    }

    public Long id() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return users.findByUsername(auth.getName())
                .map(AppUser::getPoolId)
                .orElseThrow(() -> new AccessDeniedException("No pool for this account"));
    }
}