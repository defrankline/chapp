package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.RewardTransaction;
import tz.co.chapp.money.entity.RewardWallet;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.repository.RewardTransactionRepository;
import tz.co.chapp.money.repository.RewardWalletRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RewardService {

    private final RewardWalletRepository rewardWalletRepo;
    private final RewardTransactionRepository rewardTxnRepo;
    private final WalletRepository walletRepo;
    private final SystemConfigService configService;
    private final NotificationService notificationService;

    public void earn(BigDecimal points, String reason) {
        User user = getCurrentUser();

        RewardWallet wallet = rewardWalletRepo.findByUser(user)
                .orElseGet(() -> rewardWalletRepo.save(
                        RewardWallet.builder()
                                .user(user)
                                .points(BigDecimal.ZERO)
                                .build()
                ));

        wallet.setPoints(wallet.getPoints().add(points));
        rewardWalletRepo.save(wallet);

        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(wallet)
                        .points(points)
                        .type("EARNED")
                        .reason(reason)
                        .timestamp(Instant.now())
                        .build()
        );
    }

    public void earnForUser(User user, BigDecimal points, String reason) {
        RewardWallet wallet = rewardWalletRepo.findByUser(user)
                .orElseGet(() -> rewardWalletRepo.save(
                        RewardWallet.builder()
                                .user(user)
                                .points(BigDecimal.ZERO)
                                .build()
                ));

        wallet.setPoints(wallet.getPoints().add(points));
        rewardWalletRepo.save(wallet);

        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(wallet)
                        .points(points)
                        .type("EARNED")
                        .reason(reason)
                        .timestamp(Instant.now())
                        .build()
        );
    }


    @Transactional
    public void redeem(BigDecimal points, String reason) {
        User user = getCurrentUser();

        RewardWallet wallet = rewardWalletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("No reward wallet"));

        if (wallet.getPoints().compareTo(points) < 0) {
            throw new RuntimeException("Not enough points to redeem");
        }

        // ✅ Config constraints
        BigDecimal min = configService.getDecimal("REWARD_REDEEM_MIN", BigDecimal.valueOf(10));
        BigDecimal max = configService.getDecimal("REWARD_REDEEM_MAX", BigDecimal.valueOf(1000));
        BigDecimal dailyLimit = configService.getDecimal("REWARD_REDEEM_DAILY_LIMIT", BigDecimal.valueOf(5000));
        BigDecimal conversionRate = configService.getDecimal("REWARD_REDEEM_CONVERSION", BigDecimal.ONE); // 1 point = 1 TZS default

        // ✅ Validation
        if (points.compareTo(min) < 0) {
            throw new RuntimeException("Minimum redeem is " + min + " points");
        }

        if (points.compareTo(max) > 0) {
            throw new RuntimeException("Max redeem per request is " + max + " points");
        }

        // ✅ Daily limit check
        BigDecimal redeemedToday = rewardTxnRepo.findByRewardWalletOrderByTimestampDesc(wallet).stream()
                .filter(txn -> "REDEEMED".equals(txn.getType()))
                .filter(txn -> txn.getTimestamp().isAfter(Instant.now().minusSeconds(86400)))
                .map(RewardTransaction::getPoints)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (redeemedToday.add(points).compareTo(dailyLimit) > 0) {
            throw new RuntimeException("You've reached the daily redeem limit of " + dailyLimit + " points");
        }

        // ✅ Deduct points
        wallet.setPoints(wallet.getPoints().subtract(points));
        rewardWalletRepo.save(wallet);

        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(wallet)
                        .points(points)
                        .type("REDEEMED")
                        .reason(reason != null ? reason : "Reward points redeemed")
                        .timestamp(Instant.now())
                        .build()
        );

        // ✅ Credit TZS (convert with rate if needed)
        BigDecimal amountToCredit = points.multiply(conversionRate);

        Wallet moneyWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Main wallet not found"));

        moneyWallet.setBalance(moneyWallet.getBalance().add(amountToCredit));
        walletRepo.save(moneyWallet);

        // ✅ Notify user via SMS
        notificationService.sendSms(user.getPhone(), String.format("✅ You redeemed %s points and received %s TZS in your wallet. 🎉", points, amountToCredit));
    }

    public BigDecimal getPoints() {
        return rewardWalletRepo.findByUser(getCurrentUser())
                .map(RewardWallet::getPoints)
                .orElse(BigDecimal.ZERO);
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
