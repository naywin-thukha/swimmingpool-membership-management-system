package com.pool.service;

import com.pool.dto.MemberRequest;
import com.pool.entity.Member;
import com.pool.exception.ConflictException;
import com.pool.exception.NotFoundException;
import com.pool.repository.MemberRepository;
import com.pool.security.CurrentPool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository members;
    private final CurrentPool pool;

    public MemberService(MemberRepository members, CurrentPool pool) {
        this.members = members;
        this.pool = pool;
    }

    public List<Member> all() {
        return members.findByPoolId(pool.id());
    }

    public Member get(Long id) {
        return members.findByIdAndPoolId(id, pool.id())
                .orElseThrow(() -> new NotFoundException("Member not found"));
    }

    public Member create(MemberRequest request) {
        Long poolId = pool.id();
        String cardUid = CardUid.normalize(request.cardUid());
        if (members.existsByPoolIdAndCardUid(poolId, cardUid)) {
            throw new ConflictException("This card is already assigned");
        }
        Member member = new Member();
        member.setPoolId(poolId);
        fill(member, request, cardUid);
        return members.save(member);
    }

    public Member update(Long id, MemberRequest request) {
        Member member = get(id);
        String cardUid = CardUid.normalize(request.cardUid());
        if (!cardUid.equalsIgnoreCase(member.getCardUid())
                && members.existsByPoolIdAndCardUid(member.getPoolId(), cardUid)) {
            throw new ConflictException("This card is already assigned");
        }
        fill(member, request, cardUid);
        return members.saveAndFlush(member);
    }

    public Member setActive(Long id, boolean active) {
        Member member = get(id);
        member.setActive(active);
        return members.saveAndFlush(member);
    }

    private void fill(Member member, MemberRequest request, String cardUid) {
        member.setFullName(request.fullName().trim());
        member.setPhone(request.phone().trim());
        member.setCardUid(cardUid);
    }
}