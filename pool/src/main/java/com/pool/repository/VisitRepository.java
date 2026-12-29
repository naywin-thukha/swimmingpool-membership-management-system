package com.pool.repository;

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
}