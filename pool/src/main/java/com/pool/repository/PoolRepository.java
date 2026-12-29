package com.pool.repository;

import com.pool.entity.Pool;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PoolRepository extends JpaRepository<Pool, Long> {
    Optional<Pool> findByName(String name);

    Optional<Pool> findByDeviceKeyHash(String deviceKeyHash);
}