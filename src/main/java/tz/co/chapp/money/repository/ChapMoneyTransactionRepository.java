package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.Wallet;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChapMoneyTransactionRepository extends JpaRepository<ChapMoneyTransaction, Long> {
    boolean existsByReference(String reference);
    List<ChapMoneyTransaction> findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(Wallet src, Wallet dest);
    Optional<ChapMoneyTransaction> findByReference(String reference);

    @Query("SELECT COUNT(t) FROM ChapMoneyTransaction t WHERE t.sourceWallet.user.id = :userId AND t.createdAt >= :after")
    long countBySourceWallet_User_IdAndCreatedAtAfter(@Param("userId") Long userId, @Param("after") LocalDateTime after);

}

