package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.RewardWallet;
import tz.co.chapp.money.entity.User;

import java.util.Optional;

public interface RewardWalletRepository extends JpaRepository<RewardWallet, Long> {
    Optional<RewardWallet> findByUser(User user);
}

