package com.pool.controller;

import com.pool.dto.MemberRequest;
import com.pool.entity.Member;
import com.pool.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    public List<Member> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Member get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping
    public Member create(@Valid @RequestBody MemberRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Member update(@PathVariable("id") Long id, @Valid @RequestBody MemberRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/active")
    public Member setActive(@PathVariable("id") Long id, @RequestParam("value") boolean value) {
        return service.setActive(id, value);
    }
}