package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.DarajaCallback;
import tz.co.chapp.money.dto.TopUpRequest;
import tz.co.chapp.money.service.TopUpService;

@RestController
@RequestMapping("/api/v1/topup")
@RequiredArgsConstructor
public class TopUpController {

    private final TopUpService topupService;

    @PostMapping("/initiate")
    public ResponseEntity<String> initiateTopup(@Valid @RequestBody TopUpRequest request) {
        String txnId = topupService.initiateTopup(request.getPhone(), request.getAmount());
        return ResponseEntity.ok("Top-up initiated, txnId: " + txnId);
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleCallback(@RequestBody DarajaCallback payload) {
        topupService.handleDarajaCallback(payload);
        return ResponseEntity.ok("STK callback processed");
    }
}
