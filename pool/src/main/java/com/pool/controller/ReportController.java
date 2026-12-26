package com.pool.controller;

import com.pool.dto.MonthlyRevenueResponse;
import com.pool.dto.SummaryResponse;
import com.pool.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping("/monthly-revenue")
    public List<MonthlyRevenueResponse> monthlyRevenue(@RequestParam("year") int year) {
        return service.monthlyRevenue(year);
    }

    @GetMapping("/summary")
    public SummaryResponse summary(
            @RequestParam("month") @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {
        return service.summary(month);
    }
}