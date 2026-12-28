package com.pool.repository;

import com.pool.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;


public interface VisitRepository extends JpaRepository<Visit, Long> {

    long countByMembershipId(Long membershipId);

    Optional<Visit> findByTapId(String tapId);

    boolean existsByMembershipMemberIdAndCheckInTimeAfter(Long memberId, LocalDateTime time);

    long countByCheckInTimeGreaterThanEqualAndCheckInTimeLessThan(LocalDateTime from, LocalDateTime to);

    java.util.List<Visit> findByCheckInTimeGreaterThanEqual(LocalDateTime from);

    java.util.List<Visit> findTop10ByOrderByCheckInTimeDesc();
}