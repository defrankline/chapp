package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChapMoneyTransactionRepository extends JpaRepository<ChapMoneyTransaction, Long> {
    boolean existsByReference(String reference);
    List<ChapMoneyTransaction> findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(Wallet src, Wallet dest);
    Optional<ChapMoneyTransaction> findByReference(String reference);

    @Query("SELECT COUNT(t) FROM ChapMoneyTransaction t WHERE t.sourceWallet.user.id = :userId AND t.createdAt >= :after")
    long countBySourceWallet_User_IdAndCreatedAtAfter(@Param("userId") Long userId, @Param("after") LocalDateTime after);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM ChapMoneyTransaction t " +
            "WHERE t.sourceWallet.user.id = :userId " +
            "AND t.type = tz.co.chapp.money.enums.TransactionType.TRANSFER " +
            "AND t.createdAt >= CURRENT_DATE")
    Optional<BigDecimal> sumTransfersByUserToday(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM ChapMoneyTransaction t " +
            "WHERE t.destinationWallet.id = :walletId AND t.createdAt >= :since AND t.status = 'SUCCESS'")
    Optional<BigDecimal> sumReceivedByWalletSince(@Param("walletId") Long walletId, @Param("since") LocalDateTime since);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM ChapMoneyTransaction t " +
            "WHERE t.destinationWallet.id = :walletId AND t.createdAt BETWEEN :start AND :end AND t.status = 'SUCCESS'")
    Optional<BigDecimal> sumReceivedByWalletBetween(@Param("walletId") Long walletId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<ChapMoneyTransaction> findByDestinationWalletAndStatusOrderByCreatedAtDesc(Wallet wallet, TransactionStatus status);
}

