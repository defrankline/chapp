package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.LoyaltyRedemption;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.entity.User;

import java.util.List;

public interface LoyaltyRedemptionRepository extends JpaRepository<LoyaltyRedemption, Long> {
    List<LoyaltyRedemption> findByUser(User user);
    List<LoyaltyRedemption> findByMerchant(Merchant merchant);
}


