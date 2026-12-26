package com.pool.dto;

import com.pool.entity.Membership;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MembershipResponse(
        Long id, Long memberId, String memberName,
        LocalDate startDate, LocalDate endDate,
        int visitsAllowed, long visitsUsed, long visitsRemaining,
        BigDecimal price, boolean renewal) {

    public static MembershipResponse of(Membership m, long used) {
        return new MembershipResponse(
                m.getId(), m.getMember().getId(), m.getMember().getFullName(),
                m.getStartDate(), m.getEndDate(),
                m.getVisitsAllowed(), used, Math.max(0, m.getVisitsAllowed() - used),
                m.getPrice(), m.isRenewal());
    }
}