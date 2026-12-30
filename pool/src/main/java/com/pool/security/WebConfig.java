package com.pool.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final SubscriptionInterceptor subscription;

    public WebConfig(SubscriptionInterceptor subscription) {
        this.subscription = subscription;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(subscription)
                .addPathPatterns("/api/members/**", "/api/memberships/**");
    }
}