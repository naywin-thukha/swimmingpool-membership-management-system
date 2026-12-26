package com.pool.dto;

import java.time.LocalDate;

public record TapResponse(
        boolean allowed, String message, String memberName,
        Long visitsRemaining, LocalDate expiryDate) {

    public static TapResponse denied(String message, String memberName) {
        return new TapResponse(false, message, memberName, null, null);
    }
}