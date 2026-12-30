package com.pool.repository;

import com.pool.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByPoolId(Long poolId);

    Optional<Member> findByIdAndPoolId(Long id, Long poolId);

    boolean existsByPoolIdAndCardUid(Long poolId, String cardUid);

    @Query(value = "select * from members where pool_id = :poolId and card_uid = :cardUid for update",
            nativeQuery = true)
    Optional<Member> lockByCard(@Param("poolId") Long poolId, @Param("cardUid") String cardUid);

    @Query(value = "select * from members where id = :id and pool_id = :poolId for update",
            nativeQuery = true)
    Optional<Member> lockById(@Param("id") Long id, @Param("poolId") Long poolId);
}