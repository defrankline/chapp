package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.Wallet;

import java.util.List;

public interface ChapMoneyTransactionRepository extends JpaRepository<ChapMoneyTransaction, Long> {
    boolean existsByReference(String reference);
    List<ChapMoneyTransaction> findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(Wallet src, Wallet dest);
}

