package com.pool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class Admin {
    private Admin() {
    }

    public record Create(
            @NotBlank @Size(max = 100) String poolName,
            @NotBlank @Size(max = 100) String displayName,
            @NotNull @Pattern(regexp = "[A-Za-z0-9._-]{3,50}") String username,
            @NotBlank @Size(min = 8, max = 64) String password) {
    }

    public record Reset(@NotBlank @Size(min = 8, max = 64) String password) {
    }

    public record Payment(@NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal amount) {
    }

    public record Row(Long userId, Long poolId, String poolName, String displayName,
                      String username, boolean enabled, LocalDate paidUntil, boolean readerOn) {
    }
}