package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.TopupRequest;
import tz.co.chapp.money.dto.TopupWebhookPayload;
import tz.co.chapp.money.service.WalletTopupService;

@RestController
@RequestMapping("/api/v1/wallet/topup")
@RequiredArgsConstructor
public class TopupController {

    private final WalletTopupService topupService;

    @PostMapping("/initiate")
    public ResponseEntity<String> initiateTopup(@Valid @RequestBody TopupRequest request) {
        String txnId = topupService.initiateTopup(request.getPhone(), request.getAmount());
        return ResponseEntity.ok("Top-up initiated, txnId: " + txnId);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleCallback(@RequestBody TopupWebhookPayload payload) {
        topupService.handleWebhook(
                payload.getPhone(),
                payload.getAmount(),
                payload.getStatus(),
                payload.getReference()
        );
        return ResponseEntity.ok("Webhook processed");
    }
}
