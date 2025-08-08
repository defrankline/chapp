package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.ReceiptResponse;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;

@RestController
@RequestMapping("/api/v1/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final ChapMoneyTransactionRepository txnRepo;
    private final WalletRepository walletRepo;

    @GetMapping("/{ref}")
    public ResponseEntity<ReceiptResponse> getReceipt(@PathVariable String ref) {
        ChapMoneyTransaction txn = txnRepo.findByReference(ref)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        ReceiptResponse receipt = ReceiptResponse.builder()
                .transactionType(txn.getType().name())
                .reference(txn.getReference())
                .from(txn.getSourceWallet().getUser().getPhone())
                .to(txn.getDestinationWallet().getUser().getPhone())
                .amount(txn.getAmount())
                .fee(txn.getFee())
                .description(txn.getDescription())
                .status(txn.getStatus().name())
                .timestamp(txn.getCreatedAt())
                .build();

        return ResponseEntity.ok(receipt);
    }
}

