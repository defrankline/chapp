package tz.co.chapp.money.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.co.chapp.money.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_fee_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionFeeRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PaymentType transactionType; // TRANSFER, BILL, TOPUP, etc

    private BigDecimal minAmount;

    private BigDecimal maxAmount;

    private BigDecimal flatFee;

    private BigDecimal percentageFee;

    private boolean receiverPays;

    private boolean active;

    private LocalDateTime createdAt;
}

