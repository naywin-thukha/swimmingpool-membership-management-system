package com.pool.controller;

import com.pool.dto.Admin;
import com.pool.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Map<String, String> OK = Map.of("status", "ok");
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/accounts")
    public List<Admin.Row> list() {
        return service.list();
    }

    @PostMapping("/accounts")
    public Map<String, String> create(@Valid @RequestBody Admin.Create request) {
        service.create(request);
        return OK;
    }

    @PatchMapping("/accounts/{id}/enabled")
    public Map<String, String> enabled(@PathVariable("id") Long id, @RequestParam("value") boolean value) {
        service.setEnabled(id, value);
        return OK;
    }

    @PostMapping("/accounts/{id}/reset-password")
    public Map<String, String> reset(@PathVariable("id") Long id, @Valid @RequestBody Admin.Reset request) {
        service.resetPassword(id, request.password());
        return OK;
    }

    @PostMapping("/pools/{id}/add-month")
    public Map<String, String> addMonth(@PathVariable("id") Long id, @Valid @RequestBody Admin.Payment request) {
        service.addMonth(id, request);
        return OK;
    }

    @PostMapping("/pools/{id}/device-key")
    public Map<String, String> deviceKey(@PathVariable("id") Long id) {
        return Map.of("key", service.newDeviceKey(id));
    }

    @PatchMapping("/pools/{id}/reader")
    public Map<String, String> reader(@PathVariable("id") Long id, @RequestParam("value") boolean value) {
        service.setReader(id, value);
        return OK;
    }
}