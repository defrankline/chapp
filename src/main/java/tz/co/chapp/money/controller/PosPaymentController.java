package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.PosPaymentRequest;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.PosPayment;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.repository.PosPaymentRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.service.PosPaymentService;
import tz.co.chapp.money.service.TransactionService;


@RestController
@RequestMapping("/api/v1/pos")
@RequiredArgsConstructor
public class PosPaymentController {

    private final PosPaymentService posPaymentService;
    private final PosPaymentRepository posPaymentRepo;
    private final WalletRepository walletRepo;
    private final TransactionService transactionService;

    @PostMapping("/request-payment")
    public ResponseEntity<String> createRequest(@RequestBody PosPaymentRequest request) {
        String ref = posPaymentService.createRequest(request);
        return ResponseEntity.ok("Payment request created with reference: " + ref);
    }

    @PostMapping("/pay/{reference}")
    public ResponseEntity<?> confirmPayment(@PathVariable String reference) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        PosPayment payment = posPaymentRepo.findByReferenceAndPaidFalse(reference)
                .orElseThrow(() -> new RuntimeException("Invalid or already paid"));

        if (!user.getPhone().equals(payment.getCustomerPhone())) {
            throw new RuntimeException("Unauthorized payment request");
        }

        Wallet payerWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet merchantWallet = walletRepo.findByUser(payment.getMerchant().getUser())
                .orElseThrow(() -> new RuntimeException("Merchant wallet not found"));

        ChapMoneyTransaction txn = transactionService.transfer(
                payerWallet,
                merchantWallet,
                payment.getAmount(),
                payment.getReason()
        );

        payment.setPaid(true);
        posPaymentRepo.save(payment);

        return ResponseEntity.ok("✅ Payment completed. Ref: " + txn.getReference());
    }
}


