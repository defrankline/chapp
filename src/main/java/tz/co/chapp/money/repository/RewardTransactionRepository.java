package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.RewardTransaction;
import tz.co.chapp.money.entity.RewardWallet;

import java.util.List;

public interface RewardTransactionRepository extends JpaRepository<RewardTransaction, Long> {
    List<RewardTransaction> findByRewardWalletOrderByTimestampDesc(RewardWallet rewardWallet);
}

