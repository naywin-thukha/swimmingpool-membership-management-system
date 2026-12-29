package com.pool.service;

import com.pool.dto.TapResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

// Sends each tap only to the screens of its own pool
@Component
public class TapBroadcaster {

    private final Map<Long, List<SseEmitter>> screens = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long poolId) {
        SseEmitter screen = new SseEmitter(0L);
        List<SseEmitter> list = screens.computeIfAbsent(poolId, id -> new CopyOnWriteArrayList<>());
        list.add(screen);
        screen.onCompletion(() -> list.remove(screen));
        screen.onError(e -> list.remove(screen));
        return screen;
    }

    public void publish(Long poolId, TapResponse result) {
        List<SseEmitter> list = screens.getOrDefault(poolId, List.of());
        for (SseEmitter screen : list) {
            try {
                screen.send(SseEmitter.event().name("tap").data(result, MediaType.APPLICATION_JSON));
            } catch (Exception e) {
                list.remove(screen);
            }
        }
    }
}