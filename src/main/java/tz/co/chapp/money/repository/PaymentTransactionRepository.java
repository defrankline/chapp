package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.co.chapp.money.entity.PaymentTransaction;

import java.math.BigDecimal;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentTransaction p " +
            "WHERE p.wallet.user.id = :userId AND p.type = tz.co.chapp.money.enums.PaymentType.TOPUP " +
            "AND p.timestamp >= CURRENT_DATE")
    Optional<BigDecimal> sumTopUpsToday(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM ChapMoneyTransaction t " +
            "WHERE t.sourceWallet.user.id = :userId AND t.type = tz.co.chapp.money.enums.TransactionType.WITHDRAWAL " +
            "AND t.createdAt >= CURRENT_DATE")
    Optional<BigDecimal> sumWithdrawalsToday(@Param("userId") Long userId);

}
