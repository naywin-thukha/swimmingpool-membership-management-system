package com.pool.service;

import com.pool.dto.TapRequest;
import com.pool.dto.TapResponse;
import com.pool.entity.Member;
import com.pool.entity.Membership;
import com.pool.entity.Visit;
import com.pool.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class TapService {

    private final MemberRepository members;
    private final MembershipRepository memberships;
    private final VisitRepository visits;
    private final long cooldownSeconds;

    public TapService(MemberRepository members, MembershipRepository memberships,
                      VisitRepository visits,
                      @Value("${pool.tap-cooldown-seconds:60}") long cooldownSeconds) {
        this.members = members;
        this.memberships = memberships;
        this.visits = visits;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TapResponse tap(TapRequest request, Long poolId) {
        Member member = members.lockByCard(poolId, CardUid.normalize(request.cardUid())).orElse(null);
        if (member == null) {
            return TapResponse.denied("Unknown card", null);
        }
        String name = member.getFullName();

        // Same tapId again (Wi-Fi retry): answer as before, without counting twice
        Visit earlier = visits.findByTapId(request.tapId()).orElse(null);
        if (earlier != null) {
            Membership used = earlier.getMembership();
            if (!used.getMember().getId().equals(member.getId())) {
                return TapResponse.denied("Invalid tap ID", name);
            }
            return allowed(used, name);
        }

        if (!member.isActive()) {
            return TapResponse.denied("Member is inactive", name);
        }
        if (visits.existsByMembershipMemberIdAndCheckInTimeAfter(
                member.getId(), LocalDateTime.now().minusSeconds(cooldownSeconds))) {
            return TapResponse.denied("Already checked in", name);
        }

        LocalDate today = LocalDate.now();
        var current = memberships.findByMemberIdOrderByStartDateAsc(member.getId()).stream()
                .filter(m -> !m.getStartDate().isAfter(today) && !m.getEndDate().isBefore(today))
                .toList();
        if (current.isEmpty()) {
            return TapResponse.denied("No valid membership", name);
        }
        Membership membership = current.stream()
                .filter(m -> visits.countByMembershipId(m.getId()) < m.getVisitsAllowed())
                .findFirst()
                .orElse(null);
        if (membership == null) {
            return TapResponse.denied("No visits left", name);
        }

        Visit visit = new Visit();
        visit.setMembership(membership);
        visit.setTapId(request.tapId());
        visits.saveAndFlush(visit);

        return allowed(membership, name);
    }

    private TapResponse allowed(Membership m, String name) {
        long remaining = m.getVisitsAllowed() - visits.countByMembershipId(m.getId());
        return new TapResponse(true, "Welcome", name, remaining, m.getEndDate());
    }
}