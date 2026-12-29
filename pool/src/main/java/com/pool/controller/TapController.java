package com.pool.controller;

import com.pool.dto.TapRequest;
import com.pool.dto.TapResponse;
import com.pool.entity.Pool;
import com.pool.exception.NotFoundException;
import com.pool.repository.PoolRepository;
import com.pool.security.CurrentPool;
import com.pool.security.DeviceKeys;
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
    private final PoolRepository pools;
    private final CurrentPool currentPool;

    public TapController(TapService service, TapBroadcaster broadcaster,
                         PoolRepository pools, CurrentPool currentPool) {
        this.service = service;
        this.broadcaster = broadcaster;
        this.pools = pools;
        this.currentPool = currentPool;
    }

    @PostMapping
    public TapResponse tap(@Valid @RequestBody TapRequest request,
                           @RequestHeader(name = "X-Device-Key", required = false) String key) {
        // A card reader is identified by its key, staff by their login
        Long poolId = key == null ? currentPool.id()
                : pools.findByDeviceKeyHash(DeviceKeys.hash(key)).map(Pool::getId)
                .orElseThrow(() -> new NotFoundException("Unknown card reader"));
        TapResponse result = service.tap(request, poolId);
        broadcaster.publish(poolId, result);
        return result;
    }

    @GetMapping("/stream")
    public SseEmitter stream() {
        return broadcaster.subscribe(currentPool.id());
    }
}