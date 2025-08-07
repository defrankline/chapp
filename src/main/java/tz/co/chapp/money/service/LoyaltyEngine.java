package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.*;
import tz.co.chapp.money.enums.RewardType;
import tz.co.chapp.money.repository.LoyaltyRedemptionRepository;
import tz.co.chapp.money.repository.LoyaltyRuleRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoyaltyEngine {

    private final LoyaltyRuleRepository loyaltyRuleRepo;
    private final LoyaltyRedemptionRepository redemptionRepo;
    private final WalletRepository walletRepo;
    private final RewardService rewardService;

    @Transactional
    public void applyRules(User user, Merchant merchant, BigDecimal spent, String ref) {
        List<LoyaltyRule> rules = loyaltyRuleRepo.findByMerchantAndActiveTrue(merchant);

        for (LoyaltyRule rule : rules) {
            if (spent.compareTo(rule.getMinimumSpend()) >= 0) {
                // Issue reward
                if (rule.getRewardType() == RewardType.CHAPPMONEY) {
                    Wallet wallet = walletRepo.findByUser(user)
                            .orElseThrow(() -> new RuntimeException("Wallet not found"));
                    wallet.setBalance(wallet.getBalance().add(rule.getRewardAmount()));
                    walletRepo.save(wallet);
                } else if (rule.getRewardType() == RewardType.REWARD_POINTS) {
                    rewardService.earnForUser(user, rule.getRewardAmount(), "Loyalty reward");
                }

                redemptionRepo.save(LoyaltyRedemption.builder()
                        .rule(rule)
                        .user(user)
                        .merchant(merchant)
                        .earned(rule.getRewardAmount())
                        .timestamp(LocalDateTime.now())
                        .reference(ref)
                        .build());
            }
        }
    }
}

