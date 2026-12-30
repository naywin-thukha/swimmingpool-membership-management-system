package com.pool.security;

import com.pool.exception.ConflictException;
import com.pool.service.SubscriptionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SubscriptionInterceptor implements HandlerInterceptor {

    private final SubscriptionService subscriptions;

    public SubscriptionInterceptor(SubscriptionService subscriptions) {
        this.subscriptions = subscriptions;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"GET".equals(request.getMethod()) && subscriptions.status().readOnly()) {
            throw new ConflictException("Subscription expired. Contact the software owner.");
        }
        return true;
    }
}