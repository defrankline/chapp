package tz.co.chapp.money.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.TransactionFeeRule;
import tz.co.chapp.money.enums.PaymentType;

import java.util.List;

public interface TransactionFeeRuleRepository extends JpaRepository<TransactionFeeRule, Long> {
    List<TransactionFeeRule> findByTransactionTypeAndActiveTrue(PaymentType type);
}

