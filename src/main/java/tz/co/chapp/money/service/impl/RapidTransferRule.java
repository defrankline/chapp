package tz.co.chapp.money.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tz.co.chapp.money.entity.FraudEvent;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.FraudEventRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.service.FraudRule;
import tz.co.chapp.money.service.SystemConfigService;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class RapidTransferRule implements FraudRule {

    private final ChapMoneyTransactionRepository txnRepo;
    private final FraudEventRepository fraudRepo;
    private final SystemConfigService configService;
    private final WalletRepository walletRepo;
    private final UserRepository userRepo;

    @Override
    public void evaluate(User user) {
        int threshold = configService.getInt("FRAUD_RAPID_TXN_THRESHOLD", 5);
        int windowMin = configService.getInt("FRAUD_RAPID_TXN_WINDOW", 1);

        long count = txnRepo.countBySourceWallet_User_IdAndCreatedAtAfter(
                user.getId(),
                LocalDateTime.now().minusMinutes(windowMin)
        );

        if (count >= threshold) {
            fraudRepo.save(FraudEvent.builder()
                    .user(user)
                    .reason("Rapid transfers detected: " + count + " txns in " + windowMin + "min")
                    .action("REVIEW")
                    .timestamp(LocalDateTime.now())
                    .build());

            user.increaseFraudScore(10); // +10 points for rapid transfers

            walletRepo.findByUser(user).ifPresent(wallet -> {
                wallet.setFrozen(true);
                walletRepo.save(wallet);
            });

            userRepo.save(user); // ✅ Save updated score

            System.out.printf("🚨 Rapid transfer fraud detected for %s\n", user.getPhone());
        }
    }
}

