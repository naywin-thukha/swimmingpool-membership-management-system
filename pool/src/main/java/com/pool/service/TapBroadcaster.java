package com.pool.service;

import com.pool.dto.TapResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Keeps a live connection to each open browser page and pushes taps to it
@Component
public class TapBroadcaster {

    private final List<SseEmitter> screens = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter screen = new SseEmitter(0L);   // no timeout
        screens.add(screen);
        screen.onCompletion(() -> screens.remove(screen));
        screen.onError(e -> screens.remove(screen));
        return screen;
    }

    public void publish(TapResponse result) {
        for (SseEmitter screen : screens) {
            try {
                screen.send(SseEmitter.event().name("tap").data(result, MediaType.APPLICATION_JSON));
            } catch (Exception e) {
                screens.remove(screen);   // that page was closed
            }
        }
    }
}