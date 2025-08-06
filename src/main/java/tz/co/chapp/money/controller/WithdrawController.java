package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.WithdrawRequest;
import tz.co.chapp.money.dto.WithdrawWebhookPayload;
import tz.co.chapp.money.service.WalletWithdrawService;

@RestController
@RequestMapping("/api/v1/wallet/withdraw")
@RequiredArgsConstructor
public class WithdrawController {

    private final WalletWithdrawService withdrawService;

    @PostMapping("/initiate")
    public ResponseEntity<String> withdraw(@Valid @RequestBody WithdrawRequest request) {
        String txnId = withdrawService.initiateWithdrawal(request.getPhone(), request.getAmount(), request.getReason());
        return ResponseEntity.ok("Withdrawal initiated with txnId: " + txnId);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> webhook(@RequestBody WithdrawWebhookPayload payload) {
        withdrawService.handleWebhook(
                payload.getTransactionId(),
                payload.getPhone(),
                payload.getAmount(),
                payload.getStatus(),
                payload.getReference()
        );
        return ResponseEntity.ok("Webhook processed");
    }
}

