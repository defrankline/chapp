package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.MerchantSummaryResponse;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.service.MerchantReportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/merchant/reports")
@RequiredArgsConstructor
public class MerchantReportController {

    private final MerchantReportService reportService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // ✅ GET /summary
    @GetMapping("/summary")
    public ResponseEntity<MerchantSummaryResponse> getSummary() {
        User merchant = getCurrentUser();
        return ResponseEntity.ok(reportService.getSummary(merchant));
    }

    // ✅ GET /transactions
    @GetMapping("/transactions")
    public ResponseEntity<List<ChapMoneyTransaction>> getTransactions() {
        User merchant = getCurrentUser();
        return ResponseEntity.ok(reportService.getTransactions(merchant));
    }

    // ✅ GET /revenue?from=2025-08-01&to=2025-08-06
    @GetMapping("/revenue")
    public ResponseEntity<BigDecimal> getRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        User merchant = getCurrentUser();
        return ResponseEntity.ok(reportService.getRevenue(merchant, from, to));
    }
}

