package tz.co.chapp.money.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_redemptions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyRedemption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private LoyaltyRule rule;

    @ManyToOne
    private User user;

    @ManyToOne
    private Merchant merchant;

    private BigDecimal earned;

    private LocalDateTime timestamp;

    private String reference; // optional: link to payment txn
}

