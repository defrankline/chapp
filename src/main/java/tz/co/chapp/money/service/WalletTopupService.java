package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletTopupService {

    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final WalletTransactionRepository txnRepo;
    private final RewardService rewardService;

    public String initiateTopup(String phone, BigDecimal amount) {
        // In real world, you'd call M-Pesa / Selcom API here.
        // We simulate by generating a transaction ID
        String transactionId = UUID.randomUUID().toString();
        System.out.printf("🔁 Simulating STK push to %s for amount %s (txnId: %s)%n", phone, amount, transactionId);

        // Save pending transaction (optional)

        return transactionId;
    }

    @Transactional
    public void handleWebhook(String phone, BigDecimal amount, String status, String reference) {
        if (!"SUCCESS".equalsIgnoreCase(status)) {
            System.out.println("❌ Topup failed: " + reference);
            return;
        }

        User user = userRepo.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Phone not registered"));

        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepo.save(wallet);

        txnRepo.save(WalletTransaction.builder()
                .wallet(wallet)
                .amount(amount)
                .type(TransactionType.CREDIT)
                .status(TransactionStatus.SUCCESS)
                .description("Top-up via mobile money")
                .reference(reference)
                .timestamp(LocalDateTime.now())
                .build());

        rewardService.earn(
                BigDecimal.valueOf(10), // or dynamic logic: 1% of topup?
                "Reward for top-up"
        );

        System.out.println("✅ Top-up success: " + amount + " for " + phone);
    }
}
