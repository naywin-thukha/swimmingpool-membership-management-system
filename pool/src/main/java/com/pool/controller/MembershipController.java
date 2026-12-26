package com.pool.controller;

import com.pool.dto.MembershipRequest;
import com.pool.dto.MembershipResponse;
import com.pool.service.MembershipService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService service;

    public MembershipController(MembershipService service) {
        this.service = service;
    }

    @PostMapping
    public MembershipResponse create(@Valid @RequestBody MembershipRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<MembershipResponse> forMember(@RequestParam("memberId") Long memberId) {
        return service.forMember(memberId);
    }

    @GetMapping("/expiring")
    public List<MembershipResponse> expiring(@RequestParam(name = "days", defaultValue = "7") int days) {
        return service.expiringWithin(days);
    }
}