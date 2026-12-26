package com.pool.service;

import com.pool.dto.MemberRequest;
import com.pool.entity.Member;
import com.pool.exception.ConflictException;
import com.pool.exception.NotFoundException;
import com.pool.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository members;

    public MemberService(MemberRepository members) {
        this.members = members;
    }

    public List<Member> all() {
        return members.findAll();
    }

    public Member get(Long id) {
        return members.findById(id).orElseThrow(() -> new NotFoundException("Member not found"));
    }

    public Member create(MemberRequest request) {
        String cardUid = CardUid.normalize(request.cardUid());
        if (members.existsByCardUid(cardUid)) {
            throw new ConflictException("This card is already assigned");
        }
        Member member = new Member();
        fill(member, request, cardUid);
        return members.save(member);
    }

    public Member update(Long id, MemberRequest request) {
        Member member = get(id);
        String cardUid = CardUid.normalize(request.cardUid());
        if (!cardUid.equalsIgnoreCase(member.getCardUid()) && members.existsByCardUid(cardUid)) {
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