package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.RewardTransaction;
import tz.co.chapp.money.entity.RewardWallet;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.WalletType;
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
    private final TransactionService transactionService;

    public void earn(BigDecimal points, String reason) {
        User user = getCurrentUser();
        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User wallet not found"));

        // Transfer reward from SYSTEM to USER via ledger
        transactionService.transfer(
                getSystemWallet(),
                userWallet,
                points,
                reason != null ? reason : "Reward credit"
        );

        // Log reward (separate for audit)
        RewardWallet rewardWallet = getOrCreateRewardWallet(user);
        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(rewardWallet)
                        .points(points)
                        .type("EARNED")
                        .reason(reason)
                        .timestamp(Instant.now())
                        .build()
        );
    }

    public void earnForUser(User user, BigDecimal points, String reason) {
        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User wallet not found"));

        // SYSTEM → USER transfer
        transactionService.transfer(
                getSystemWallet(),
                userWallet,
                points,
                reason != null ? reason : "Referral reward"
        );

        // Log in RewardWallet for audit
        RewardWallet rewardWallet = getOrCreateRewardWallet(user);
        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(rewardWallet)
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
        RewardWallet rewardWallet = rewardWalletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("No reward wallet"));

        // Config constraints
        BigDecimal min = configService.getDecimal("REWARD_REDEEM_MIN", BigDecimal.valueOf(10));
        BigDecimal max = configService.getDecimal("REWARD_REDEEM_MAX", BigDecimal.valueOf(1000));
        BigDecimal dailyLimit = configService.getDecimal("REWARD_REDEEM_DAILY_LIMIT", BigDecimal.valueOf(5000));
        BigDecimal conversionRate = configService.getDecimal("REWARD_REDEEM_CONVERSION", BigDecimal.ONE);

        // Validations
        if (points.compareTo(min) < 0) {
            throw new RuntimeException("Minimum redeem is " + min + " points");
        }
        if (points.compareTo(max) > 0) {
            throw new RuntimeException("Max redeem per request is " + max + " points");
        }

        // Daily limit check
        BigDecimal redeemedToday = rewardTxnRepo.findByRewardWalletOrderByTimestampDesc(rewardWallet).stream()
                .filter(txn -> "REDEEMED".equals(txn.getType()))
                .filter(txn -> txn.getTimestamp().isAfter(Instant.now().minusSeconds(86400)))
                .map(RewardTransaction::getPoints)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (redeemedToday.add(points).compareTo(dailyLimit) > 0) {
            throw new RuntimeException("You've reached the daily redeem limit of " + dailyLimit + " points");
        }

        // Deduct points
        rewardWallet.setPoints(rewardWallet.getPoints().subtract(points));
        rewardWalletRepo.save(rewardWallet);

        rewardTxnRepo.save(
                RewardTransaction.builder()
                        .rewardWallet(rewardWallet)
                        .points(points)
                        .type("REDEEMED")
                        .reason(reason != null ? reason : "Reward points redeemed")
                        .timestamp(Instant.now())
                        .build()
        );

        // Convert points → TZS
        BigDecimal amountToCredit = points.multiply(conversionRate);

        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("User wallet not found"));

        transactionService.transfer(
                getSystemWallet(),
                userWallet,
                amountToCredit,
                "Reward redemption: " + reason
        );

        notificationService.sendSms(
                user.getPhone(),
                String.format("✅ You redeemed %s points and received %s TZS in your wallet. 🎉", points, amountToCredit)
        );
    }

    public BigDecimal getPoints() {
        return rewardWalletRepo.findByUser(getCurrentUser())
                .map(RewardWallet::getPoints)
                .orElse(BigDecimal.ZERO);
    }

    private RewardWallet getOrCreateRewardWallet(User user) {
        return rewardWalletRepo.findByUser(user)
                .orElseGet(() -> rewardWalletRepo.save(
                        RewardWallet.builder()
                                .user(user)
                                .points(BigDecimal.ZERO)
                                .build()
                ));
    }

    private Wallet getSystemWallet() {
        return walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not configured"));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
