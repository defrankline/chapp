package tz.co.chapp.money.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.co.chapp.money.enums.RewardType;

import java.math.BigDecimal;

@Entity
@Table(name = "loyalty_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Merchant merchant;

    private BigDecimal minimumSpend; // e.g., 50000

    private BigDecimal rewardAmount; // e.g., 1000 (ChappMoney or points)

    @Enumerated(EnumType.STRING)
    private RewardType rewardType;

    private boolean active;

    private String description;
}

