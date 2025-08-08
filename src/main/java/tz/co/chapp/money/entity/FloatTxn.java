package tz.co.chapp.money.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.co.chapp.money.enums.FloatTxnType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "float_txns")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FloatTxn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reference;

    @ManyToOne
    private User agent;

    @Enumerated(EnumType.STRING)
    private FloatTxnType type; // DEPOSIT or WITHDRAWAL

    private BigDecimal amount;

    private String targetPhone;

    private String description;

    private LocalDateTime timestamp;
}

