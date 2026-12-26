package com.pool.controller;

import com.pool.dto.TapRequest;
import com.pool.dto.TapResponse;
import com.pool.service.TapService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/taps")
public class TapController {

    private final TapService service;

    public TapController(TapService service) {
        this.service = service;
    }

    @PostMapping
    public TapResponse tap(@Valid @RequestBody TapRequest request) {
        return service.tap(request);
    }
}