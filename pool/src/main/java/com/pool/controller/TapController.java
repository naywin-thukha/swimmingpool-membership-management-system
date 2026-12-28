package com.pool.controller;

import com.pool.dto.TapRequest;
import com.pool.dto.TapResponse;
import com.pool.service.TapBroadcaster;
import com.pool.service.TapService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/taps")
public class TapController {

    private final TapService service;
    private final TapBroadcaster broadcaster;

    public TapController(TapService service, TapBroadcaster broadcaster) {
        this.service = service;
        this.broadcaster = broadcaster;
    }

    @PostMapping
    public TapResponse tap(@Valid @RequestBody TapRequest request) {
        TapResponse result = service.tap(request);
        broadcaster.publish(result);
        return result;
    }

    @GetMapping("/stream")
    public SseEmitter stream() {
        return broadcaster.subscribe();
    }
}