package com.pool.repository;

import com.pool.entity.Member;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByCardUid(String cardUid);

    // Locks the member row, so two requests for one member run one after the other
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.cardUid = :cardUid")
    Optional<Member> lockByCardUid(@Param("cardUid") String cardUid);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.id = :id")
    Optional<Member> lockById(@Param("id") Long id);
}