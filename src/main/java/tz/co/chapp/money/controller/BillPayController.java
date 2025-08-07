package tz.co.chapp.money.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.BillPaymentRequest;
import tz.co.chapp.money.dto.BillVerificationRequest;
import tz.co.chapp.money.dto.BillVerificationResponse;
import tz.co.chapp.money.entity.BillPayment;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.service.BillPayService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bill-pay")
@RequiredArgsConstructor
public class BillPayController {

    private final BillPayService billPayService;

    @PostMapping("/verify")
    public ResponseEntity<BillVerificationResponse> verify(@RequestBody BillVerificationRequest req) {
        return ResponseEntity.ok(billPayService.verify(req));
    }

    @PostMapping("/confirm")
    public ResponseEntity<String> confirm(@RequestBody BillPaymentRequest request) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String txnRef = billPayService.confirm(request, user);
        return ResponseEntity.ok("✅ Bill paid. Transaction Ref: " + txnRef);
    }

    @GetMapping("/history")
    public ResponseEntity<List<BillPayment>> history() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(billPayService.getUserPayments(user));
    }
}

