package com.pool.service;

import com.pool.dto.MonthlyRevenueResponse;
import com.pool.dto.SummaryResponse;
import com.pool.entity.Payment;
import com.pool.repository.PaymentRepository;
import com.pool.repository.VisitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.IntStream;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final PaymentRepository payments;
    private final VisitRepository visits;

    public ReportService(PaymentRepository payments, VisitRepository visits) {
        this.payments = payments;
        this.visits = visits;
    }

    public List<MonthlyRevenueResponse> monthlyRevenue(int year) {
        List<Payment> paid = paidBetween(
                LocalDateTime.of(year, 1, 1, 0, 0), LocalDateTime.of(year + 1, 1, 1, 0, 0));
        return IntStream.rangeClosed(1, 12).mapToObj(month -> {
            List<Payment> inMonth = paid.stream()
                    .filter(p -> p.getPaidAt().getMonthValue() == month)
                    .toList();
            return new MonthlyRevenueResponse(month, inMonth.size(), total(inMonth));
        }).toList();
    }

    public SummaryResponse summary(YearMonth month) {
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay();
        List<Payment> paid = paidBetween(from, to);

        Map<String, BigDecimal> byMethod = new TreeMap<>();
        paid.forEach(p -> byMethod.merge(p.getPaymentMethod(), p.getAmount(), BigDecimal::add));
        long renewals = paid.stream().filter(p -> p.getMembership().isRenewal()).count();

        return new SummaryResponse(month.toString(), total(paid), byMethod,
                paid.size() - renewals, renewals,
                visits.countByCheckInTimeGreaterThanEqualAndCheckInTimeLessThan(from, to));
    }

    private List<Payment> paidBetween(LocalDateTime from, LocalDateTime to) {
        return payments.findByPaidAtGreaterThanEqualAndPaidAtLessThan(from, to);
    }

    private BigDecimal total(List<Payment> list) {
        return list.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}