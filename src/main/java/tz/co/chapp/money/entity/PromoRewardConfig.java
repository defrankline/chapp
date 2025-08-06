package tz.co.chapp.money.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "promo_reward_configs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoRewardConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type; // e.g., REFERRAL_REFERRER, REFERRAL_REFEREE

    private BigDecimal bonus;

    private Instant startAt;

    private Instant endAt;
}

