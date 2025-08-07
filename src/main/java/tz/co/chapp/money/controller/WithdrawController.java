package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.DarajaB2CCallback;
import tz.co.chapp.money.dto.WithdrawRequest;
import tz.co.chapp.money.service.WithdrawService;

@RestController
@RequestMapping("/api/v1/withdraw")
@RequiredArgsConstructor
public class WithdrawController {

    private final WithdrawService withdrawService;

    @PostMapping("/initiate")
    public ResponseEntity<String> initiateWithdraw(@Valid @RequestBody WithdrawRequest request) {
        String reference = withdrawService.initiateWithdrawal(
                request.getPhone(),
                request.getAmount(),
                request.getReason()
        );
        return ResponseEntity.ok("Withdrawal initiated with reference: " + reference);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleB2CWebhook(@RequestBody DarajaB2CCallback callback) {
        withdrawService.handleB2CCallback(callback);
        return ResponseEntity.ok("Webhook processed");
    }
}
