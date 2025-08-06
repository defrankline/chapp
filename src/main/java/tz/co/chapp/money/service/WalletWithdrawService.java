package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.entity.WalletTransaction;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.TransactionType;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.repository.WalletTransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletWithdrawService {

    private final WalletRepository walletRepo;
    private final WalletTransactionRepository txnRepo;
    private final UserRepository userRepo;

    public String initiateWithdrawal(String phone, BigDecimal amount, String reason) {
        User user = getCurrentUser();

        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        String txnId = UUID.randomUUID().toString();

        // Mark as pending & reserve funds
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepo.save(wallet);

        txnRepo.save(WalletTransaction.builder()
                .wallet(wallet)
                .amount(amount)
                .type(TransactionType.DEBIT)
                .status(TransactionStatus.PENDING)
                .description(reason != null ? reason : "Withdraw to " + phone)
                .reference(txnId)
                .timestamp(LocalDateTime.now())
                .build());

        // In real life, you'd call PSP API here and pass the txnId
        System.out.printf("📤 Simulating withdrawal to %s (amount: %s, txnId: %s)%n", phone, amount, txnId);

        return txnId;
    }

    @Transactional
    public void handleWebhook(String txnId, String phone, BigDecimal amount, String status, String reference) {
        Optional<WalletTransaction> txnOpt = txnRepo.findAll().stream()
                .filter(t -> txnId.equals(t.getReference()))
                .findFirst();

        if (txnOpt.isEmpty()) {
            throw new RuntimeException("Transaction not found: " + txnId);
        }

        WalletTransaction txn = txnOpt.get();

        if ("SUCCESS".equalsIgnoreCase(status)) {
            txn.setStatus(TransactionStatus.SUCCESS);
            txn.setReference(reference); // updated PSP reference
            txn.setDescription("Withdrawal to " + phone);
            txn.setTimestamp(LocalDateTime.now());

            txnRepo.save(txn);
            System.out.println("✅ Withdrawal confirmed: " + reference);
        } else {
            // Reverse balance
            Wallet wallet = txn.getWallet();
            wallet.setBalance(wallet.getBalance().add(amount));
            walletRepo.save(wallet);

            txn.setStatus(TransactionStatus.FAILED);
            txn.setDescription("Withdrawal failed for " + phone);
            txn.setTimestamp(LocalDateTime.now());

            txnRepo.save(txn);
            System.out.println("❌ Withdrawal failed. Reversed amount: " + amount);
        }
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
