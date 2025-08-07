package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.TransferRequest;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.entity.WalletTransaction;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.service.TransactionService;
import tz.co.chapp.money.service.WalletService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    private final TransactionService transactionService;
    private final WalletRepository walletRepo;

    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance() {
        return ResponseEntity.ok(walletService.getBalance());
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody TransferRequest request) {
        User current = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Wallet sourceWallet = walletRepo.findByUser(current)
                .orElseThrow(() -> new RuntimeException("Source wallet not found"));

        Wallet destinationWallet = walletRepo.findById(request.getDestinationWalletId())
                .orElseThrow(() -> new RuntimeException("Destination wallet not found"));

        ChapMoneyTransaction txn = transactionService.transfer(
                sourceWallet,
                destinationWallet,
                request.getAmount(),
                request.getReason()
        );

        return ResponseEntity.ok(txn);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<WalletTransaction>> transactions() {
        return ResponseEntity.ok(walletService.getTransactions());
    }
}

