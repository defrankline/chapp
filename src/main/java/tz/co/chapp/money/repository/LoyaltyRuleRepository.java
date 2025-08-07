package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.LoyaltyRule;
import tz.co.chapp.money.entity.Merchant;

import java.util.List;

public interface LoyaltyRuleRepository extends JpaRepository<LoyaltyRule, Long> {
    List<LoyaltyRule> findByMerchantAndActiveTrue(Merchant merchant);
}


