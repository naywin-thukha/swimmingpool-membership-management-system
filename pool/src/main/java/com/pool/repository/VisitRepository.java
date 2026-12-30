package com.pool.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pool.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    long countByMembershipId(Long membershipId);

    Optional<Visit> findByTapId(String tapId);

    boolean existsByMembershipMemberIdAndCheckInTimeAfter(Long memberId, LocalDateTime time);

    long countByMembershipMemberPoolIdAndCheckInTimeGreaterThanEqualAndCheckInTimeLessThan(
            Long poolId, LocalDateTime from, LocalDateTime to);

    List<Visit> findByMembershipMemberPoolIdAndCheckInTimeGreaterThanEqual(Long poolId, LocalDateTime from);

    List<Visit> findTop10ByMembershipMemberPoolIdOrderByCheckInTimeDesc(Long poolId);

    @Query("select v.membership.id, count(v) from Visit v "
            + "where v.membership.member.poolId = :poolId group by v.membership.id")
    List<Object[]> countPerMembership(@Param("poolId") Long poolId);
}