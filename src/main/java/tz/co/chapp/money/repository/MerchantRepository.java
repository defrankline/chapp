package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.entity.User;

import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {
    Optional<Merchant> findByUser(User merchantUser);
}
