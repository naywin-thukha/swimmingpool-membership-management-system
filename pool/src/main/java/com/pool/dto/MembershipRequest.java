package com.pool.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MembershipRequest(
        @NotNull Long memberId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal price,
        @NotBlank @Size(max = 20) String paymentMethod) {
}