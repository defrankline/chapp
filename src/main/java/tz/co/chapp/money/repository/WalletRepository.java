package tz.co.chapp.money.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUser(User user);
}

