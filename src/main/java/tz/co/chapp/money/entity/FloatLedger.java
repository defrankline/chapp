package tz.co.chapp.money.entity;


import jakarta.persistence.*;
import lombok.*;
import tz.co.chapp.money.enums.FloatTxnType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "float_ledger")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloatLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private FloatTxnType type;

    private String source; // MNO, BANK, SELCOM, SYSTEM

    private String reference; // External or internal txn ref

    private String description;

    private LocalDateTime timestamp;
}

