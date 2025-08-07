package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.entity.MerchantTransaction;

import java.util.List;

@Repository
public interface MerchantTransactionRepository extends JpaRepository<MerchantTransaction, Long> {
    List<MerchantTransaction> findByMerchantOrderByTimestampDesc(Merchant merchant);
}
