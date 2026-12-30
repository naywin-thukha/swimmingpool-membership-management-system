package com.pool.controller;

import com.pool.dto.SubscriptionStatus;
import com.pool.service.SubscriptionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscription")
public class SubscriptionController {

    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @GetMapping
    public SubscriptionStatus status() {
        return service.status();
    }
}