package com.pool.security;

import com.pool.entity.AppUser;
import com.pool.repository.AppUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class ActiveAccountFilter extends OncePerRequestFilter {

    private final AppUserRepository users;

    public ActiveAccountFilter(AppUserRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && !(auth instanceof AnonymousAuthenticationToken)) {
            AppUser u = users.findByUsername(auth.getName()).orElse(null);
            boolean hasRole = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().startsWith("ROLE_"));
            if (u == null || !u.isEnabled() || u.isLocked() || (u.isMustChangePassword() && hasRole)) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                SecurityContextHolder.clearContext();
                if (req.getRequestURI().startsWith("/api/")) res.setStatus(401);
                else res.sendRedirect("/login.html");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}