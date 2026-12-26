package com.pool.service;

import java.util.Locale;

final class CardUid {
    private CardUid() {
    }

    // "a1:b2 c3-d4" and "A1B2C3D4" are the same card
    static String normalize(String raw) {
        return raw.replaceAll("[\\s:-]", "").toUpperCase(Locale.ROOT);
    }
}