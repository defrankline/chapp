package tz.co.chapp.money.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tz.co.chapp.money.entity.FraudEvent;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.FraudEventRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.service.FraudRule;
import tz.co.chapp.money.service.SystemConfigService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class LargeTransferRule implements FraudRule {

    private final FraudEventRepository fraudRepo;
    private final SystemConfigService configService;
    private final WalletRepository walletRepo;
    private final UserRepository userRepo;

    @Override
    public void evaluate(User user) {
        BigDecimal limit = configService.getDecimal("FRAUD_LARGE_TXN_LIMIT", BigDecimal.valueOf(1_000_000));
        BigDecimal lastAmount = user.getLastTransactionAmount(); // You may store this in context/thread

        if (lastAmount != null && lastAmount.compareTo(limit) > 0) {
            fraudRepo.save(FraudEvent.builder()
                    .user(user)
                    .reason("Unusually large transfer: " + lastAmount + " TZS")
                    .action("REVIEW")
                    .timestamp(LocalDateTime.now())
                    .build());

            user.increaseFraudScore(20); // +20 for large txns

            walletRepo.findByUser(user).ifPresent(wallet -> {
                wallet.setFrozen(true);
                walletRepo.save(wallet);
            });

            userRepo.save(user); // ✅ Save updated score


            System.out.printf("🚨 Large transfer fraud detected for %s: %s TZS\n", user.getPhone(), lastAmount);
        }
    }
}

