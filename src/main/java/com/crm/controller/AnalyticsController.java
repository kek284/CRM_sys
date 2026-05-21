package com.crm.controller;

import com.crm.dto.BestPeriodResponse;
import com.crm.entity.Seller;
import com.crm.servise.AnalyticsService;
import com.crm.servise.AnalyticsService.Granularity;
import com.crm.servise.AnalyticsService.PeriodType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Profile("!nodb")
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/top-seller")
    public ResponseEntity<Seller> getTopSeller(
            @RequestParam("start") @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime end
    ) {
        return ResponseEntity.ok(analyticsService.getTopSeller(start, end));
    }

    @GetMapping("/top-seller/by-period")
    public ResponseEntity<Seller> getTopSellerByPeriod(
            @RequestParam("period") PeriodType period,
            @RequestParam("date") @DateTimeFormat(iso = ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(analyticsService.getTopSellerByPeriod(period, date));
    }


    @GetMapping("/sellers/low-sum")
    public ResponseEntity<List<Seller>> getSellersWithLowSum(
            @RequestParam("limit") BigDecimal limit,
            @RequestParam("start") @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime start,
            @RequestParam("end") @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime end
    ) {
        return ResponseEntity.ok(analyticsService.getSellersWithLowSum(limit, start, end));
    }

    @GetMapping("/sellers/low-sum/by-period")
    public ResponseEntity<List<Seller>> getSellersWithLowSumByPeriod(
            @RequestParam("limit") BigDecimal limit,
            @RequestParam("period") PeriodType period,
            @RequestParam("date") @DateTimeFormat(iso = ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(analyticsService.getSellersWithLowSumByPeriod(limit, period, date));
    }


    @GetMapping("/sellers/{sellerId}/best-period")
    public BestPeriodResponse getBestPeriod(
            @PathVariable("sellerId") Long sellerId,
            @RequestParam(name = "granularity", defaultValue = "DAY") Granularity granularity
    ) {
        return analyticsService.getBestPeriod(sellerId, granularity);
    }
}
