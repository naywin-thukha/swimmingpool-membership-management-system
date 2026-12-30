package com.pool.service;

import com.pool.dto.DashboardResponse;
import com.pool.entity.Visit;
import com.pool.repository.MembershipRepository;
import com.pool.repository.VisitRepository;
import com.pool.security.CurrentPool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final VisitRepository visits;
    private final MembershipRepository memberships;
    private final CurrentPool pool;

    public DashboardService(VisitRepository visits, MembershipRepository memberships,
                            CurrentPool pool) {
        this.visits = visits;
        this.memberships = memberships;
        this.pool = pool;
    }

    public DashboardResponse get() {
        Long poolId = pool.id();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.minusDays(6);
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate from = weekStart.isBefore(monthStart) ? weekStart : monthStart;
        List<Visit> list = visits.findByMembershipMemberPoolIdAndCheckInTimeGreaterThanEqual(
                poolId, from.atStartOfDay());

        Map<String, Long> daily = new LinkedHashMap<>();
        for (LocalDate d = weekStart; !d.isAfter(today); d = d.plusDays(1)) {
            LocalDate day = d;
            daily.put(day.toString().substring(5), list.stream()
                    .filter(v -> v.getCheckInTime().toLocalDate().equals(day)).count());
        }

        Map<Integer, Long> hours = new TreeMap<>();
        list.stream()
                .filter(v -> !v.getCheckInTime().toLocalDate().isBefore(monthStart))
                .forEach(v -> hours.merge(v.getCheckInTime().getHour(), 1L, Long::sum));
        Map<String, Long> peak = new LinkedHashMap<>();
        hours.forEach((hour, count) -> peak.put(hour + "h", count));

        long visitsToday = list.stream()
                .filter(v -> v.getCheckInTime().toLocalDate().equals(today)).count();

        Map<Long, Long> used = visits.countPerMembership(poolId).stream()
                .collect(java.util.stream.Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));

        long active = memberships.findByMemberPoolId(poolId).stream()
                .filter(m -> m.getMember().isActive())
                .filter(m -> !m.getStartDate().isAfter(today) && !m.getEndDate().isBefore(today))
                .filter(m -> used.getOrDefault(m.getId(), 0L) < m.getVisitsAllowed())
                .count();

        var recent = visits.findTop10ByMembershipMemberPoolIdOrderByCheckInTimeDesc(poolId).stream()
                .map(v -> new DashboardResponse.CheckIn(
                        v.getMembership().getMember().getFullName(), v.getCheckInTime()))
                .toList();

        return new DashboardResponse(visitsToday, active, daily, peak, recent);
    }
}