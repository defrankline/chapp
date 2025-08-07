package tz.co.chapp.money.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.co.chapp.money.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "scheduled_payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduledPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Wallet wallet; // Source wallet

    @ManyToOne
    private Wallet destinationWallet; // ✅ Add this

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentType type;

    private LocalDateTime scheduledFor;

    private String description;

    private boolean processed;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}


