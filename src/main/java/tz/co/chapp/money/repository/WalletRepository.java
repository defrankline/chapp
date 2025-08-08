package tz.co.chapp.money.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.WalletType;

import java.math.BigDecimal;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUser(User user);
    Optional<Wallet> findByType(WalletType type);
    long countByType(WalletType type);

    @Query("SELECT COALESCE(SUM(w.balance), 0) FROM Wallet w WHERE w.type = :type")
    BigDecimal sumBalanceByType(@Param("type") WalletType type);

    Optional<Wallet> findByUserAndType(User user, WalletType type);

}

