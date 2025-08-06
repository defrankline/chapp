package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.BillPaymentRequest;
import tz.co.chapp.money.dto.PaymentRequest;
import tz.co.chapp.money.service.PaymentService;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PurchaseController {

    private final PaymentService paymentService;

    @PostMapping("/purchase")
    public ResponseEntity<?> makePurchase(@RequestBody PaymentRequest req) {
        paymentService.processPurchase(req);
        return ResponseEntity.ok("Purchase initiated successfully");
    }

    @PostMapping("/pay-bill")
    public ResponseEntity<?> payBill(@RequestBody BillPaymentRequest req) {
        paymentService.processBillPayment(req);
        return ResponseEntity.ok("Bill payment submitted");
    }
}

