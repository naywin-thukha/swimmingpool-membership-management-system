package com.pool.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TapRequest(
        @NotBlank @Size(max = 32) String cardUid,
        @NotBlank @Size(min = 36, max = 36) String tapId) {
}