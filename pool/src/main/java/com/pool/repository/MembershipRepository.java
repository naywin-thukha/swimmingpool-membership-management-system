package com.pool.repository;

import com.pool.entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByMemberIdOrderByStartDateAsc(Long memberId);

    boolean existsByMemberId(Long memberId);

    List<Membership> findByMemberPoolId(Long poolId);

    @Query("select m from Membership m join fetch m.member "
            + "where m.member.poolId = :poolId and m.endDate between :from and :to order by m.endDate")
    List<Membership> findEndingBetween(@Param("poolId") Long poolId,
                                       @Param("from") LocalDate from, @Param("to") LocalDate to);
}