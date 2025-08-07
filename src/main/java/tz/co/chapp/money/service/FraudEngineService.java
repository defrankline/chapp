package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.FraudEvent;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.FraudEventRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class FraudEngineService {

    private final FraudEventRepository fraudRepo;
    private final ChapMoneyTransactionRepository txnRepo;
    private final WalletRepository walletRepo;
    private final SystemConfigService configService;
    private final List<FraudRule> rules;
    private final UserRepository userRepo;

    public void checkRapidTransfers(User user) {
        int threshold = configService.getInt("FRAUD_RAPID_TXN_THRESHOLD", 5);
        int windowMinutes = configService.getInt("FRAUD_RAPID_TXN_WINDOW", 1);

        long count = txnRepo.countBySourceWallet_User_IdAndCreatedAtAfter(
                user.getId(),
                LocalDateTime.now().minusMinutes(windowMinutes)
        );

        if (count >= threshold) {
            fraudRepo.save(FraudEvent.builder()
                    .user(user)
                    .reason("More than " + threshold + " transfers in " + windowMinutes + " min")
                    .action("REVIEW")
                    .timestamp(LocalDateTime.now())
                    .build());

            System.out.printf("🚨 Fraud Alert: %s transfers in %s min by %s%n", count, windowMinutes, user.getPhone());

            // Optional: Freeze wallet
            walletRepo.findByUser(user).ifPresent(wallet -> {
                wallet.setFrozen(true);
                walletRepo.save(wallet);
                System.out.println("❄️ Wallet frozen for fraud review: " + user.getPhone());
            });
        }
    }

    public void evaluate(User user, BigDecimal amount) {
        // Set transaction context
        user.setLastTransactionAmount(amount);

        rules.forEach(rule -> {
            try {
                rule.evaluate(user); // May increase fraudScore
            } catch (Exception ex) {
                System.err.println("⚠️ Fraud rule failed: " + rule.getClass().getSimpleName());
            }
        });

        // Reset context
        user.setLastTransactionAmount(null);

        // Auto freeze if fraud score exceeds threshold
        int maxScore = configService.getInt("FRAUD_MAX_SCORE", 50);
        if (user.getFraudScore() >= maxScore) {
            walletRepo.findByUser(user).ifPresent(wallet -> {
                if (!wallet.isFrozen()) {
                    wallet.setFrozen(true);
                    walletRepo.save(wallet);
                    System.out.printf("❄️ Auto-freeze: Wallet frozen for user %s due to fraud score %d\n",
                            user.getPhone(), user.getFraudScore());
                }
            });
        }

        // Save updated user (fraudScore may have changed)
        userRepo.save(user);
    }
}



