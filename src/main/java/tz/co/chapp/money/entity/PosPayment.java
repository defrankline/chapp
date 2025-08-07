package tz.co.chapp.money.entity;


import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pos_payment_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosPayment {
    @Id
    private String reference; // UUID or custom

    @ManyToOne
    private Merchant merchant;

    @Column(nullable = false)
    private String customerPhone;

    private BigDecimal amount;
    private String reason;
    private boolean paid;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}

