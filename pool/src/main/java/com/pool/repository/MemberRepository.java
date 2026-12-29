package com.pool.repository;

import com.pool.entity.Member;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByPoolId(Long poolId);

    Optional<Member> findByIdAndPoolId(Long id, Long poolId);

    boolean existsByPoolIdAndCardUid(Long poolId, String cardUid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.poolId = :poolId and m.cardUid = :cardUid")
    Optional<Member> lockByCard(@Param("poolId") Long poolId, @Param("cardUid") String cardUid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.id = :id and m.poolId = :poolId")
    Optional<Member> lockById(@Param("id") Long id, @Param("poolId") Long poolId);
}