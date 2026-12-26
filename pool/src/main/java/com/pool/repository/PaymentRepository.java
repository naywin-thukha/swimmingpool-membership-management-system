package com.pool.repository;

import com.pool.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByPaidAtGreaterThanEqualAndPaidAtLessThan(LocalDateTime from, LocalDateTime to);
}