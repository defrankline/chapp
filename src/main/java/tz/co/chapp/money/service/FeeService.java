package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.TransactionFeeRule;
import tz.co.chapp.money.enums.PaymentType;
import tz.co.chapp.money.repository.TransactionFeeRuleRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeeService {

    private final TransactionFeeRuleRepository ruleRepo;

    public BigDecimal calculateFee(PaymentType type, BigDecimal amount) {
        List<TransactionFeeRule> rules = ruleRepo.findByTransactionTypeAndActiveTrue(type);

        for (TransactionFeeRule rule : rules) {
            if (amount.compareTo(rule.getMinAmount()) >= 0 &&
                    amount.compareTo(rule.getMaxAmount()) <= 0) {

                BigDecimal percentFee = amount.multiply(rule.getPercentageFee().divide(BigDecimal.valueOf(100)));
                return rule.getFlatFee().add(percentFee);
            }
        }

        return BigDecimal.ZERO; // Default fallback
    }

    public boolean isReceiverPaying(PaymentType type, BigDecimal amount) {
        return ruleRepo.findByTransactionTypeAndActiveTrue(type).stream()
                .filter(r -> amount.compareTo(r.getMinAmount()) >= 0 && amount.compareTo(r.getMaxAmount()) <= 0)
                .findFirst()
                .map(TransactionFeeRule::isReceiverPays)
                .orElse(false);
    }
}

