package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.TransferRequest;
import tz.co.chapp.money.entity.WalletTransaction;
import tz.co.chapp.money.service.WalletService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance() {
        return ResponseEntity.ok(walletService.getBalance());
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest req) {
        walletService.transfer(req.getToUserId(), req.getAmount(), req.getReason());
        return ResponseEntity.ok("Transfer successful");
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<WalletTransaction>> transactions() {
        return ResponseEntity.ok(walletService.getTransactions());
    }
}

