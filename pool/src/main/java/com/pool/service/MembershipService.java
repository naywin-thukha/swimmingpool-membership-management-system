package com.pool.service;

import com.pool.dto.MembershipRequest;
import com.pool.dto.MembershipResponse;
import com.pool.entity.Member;
import com.pool.entity.Membership;
import com.pool.entity.Payment;
import com.pool.exception.ConflictException;
import com.pool.exception.NotFoundException;
import com.pool.repository.*;
import com.pool.security.CurrentPool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class MembershipService {

    private final MemberRepository members;
    private final MembershipRepository memberships;
    private final VisitRepository visits;
    private final PaymentRepository payments;
    private final CurrentPool pool;

    public MembershipService(MemberRepository members, MembershipRepository memberships,
                             VisitRepository visits, PaymentRepository payments, CurrentPool pool) {
        this.members = members;
        this.memberships = memberships;
        this.visits = visits;
        this.payments = payments;
        this.pool = pool;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public MembershipResponse create(MembershipRequest request) {
        Member member = members.lockById(request.memberId(), pool.id())
                .orElseThrow(() -> new NotFoundException("Member not found"));
        if (!member.isActive()) {
            throw new ConflictException("Member is inactive");
        }

        LocalDate today = LocalDate.now();
        LocalDate start = memberships.findByMemberIdOrderByStartDateAsc(member.getId()).stream()
                .filter(m -> !m.getEndDate().isBefore(today))
                .filter(m -> visits.countByMembershipId(m.getId()) < m.getVisitsAllowed())
                .map(m -> m.getEndDate().plusDays(1))
                .max(LocalDate::compareTo)
                .orElse(today);

        Membership membership = new Membership();
        membership.setRenewal(memberships.existsByMemberId(member.getId()));
        membership.setMember(member);
        membership.setStartDate(start);
        membership.setEndDate(start.plusMonths(2));
        membership.setVisitsAllowed(30);
        membership.setPrice(request.price());
        memberships.save(membership);

        Payment payment = new Payment();
        payment.setMembership(membership);
        payment.setAmount(request.price());
        payment.setPaymentMethod(request.paymentMethod().trim().toUpperCase(Locale.ROOT));
        payments.save(payment);

        return MembershipResponse.of(membership, 0);
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> forMember(Long memberId) {
        members.findByIdAndPoolId(memberId, pool.id())
                .orElseThrow(() -> new NotFoundException("Member not found"));
        return memberships.findByMemberIdOrderByStartDateAsc(memberId).stream()
                .map(m -> MembershipResponse.of(m, visits.countByMembershipId(m.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> expiringWithin(int days) {
        LocalDate today = LocalDate.now();
        return memberships.findEndingBetween(pool.id(), today, today.plusDays(days)).stream()
                .map(m -> MembershipResponse.of(m, visits.countByMembershipId(m.getId())))
                .toList();
    }
}