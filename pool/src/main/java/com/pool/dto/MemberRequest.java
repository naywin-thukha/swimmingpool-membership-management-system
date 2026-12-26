package com.pool.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MemberRequest(
        @NotBlank @Size(max = 100) String fullName,
        @NotBlank @Size(max = 25) String phone,
        @NotBlank @Size(max = 32) String cardUid) {
}