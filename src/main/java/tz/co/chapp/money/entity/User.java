package tz.co.chapp.money.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.co.chapp.money.enums.KycStatus;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String phone;

    private String fullName;

    private String password; // Encrypted PIN

    private String nationalId;

    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = false, fetch = FetchType.LAZY)
    private Set<Wallet> wallets = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;

    @Column(unique = true)
    private String referralCode;

    @ManyToOne
    private User referredBy;

    @Column(name = "fcm_token")
    private String fcmToken;

    @Column(name = "fraud_score", nullable = false)
    private int fraudScore = 0;

    @Column(nullable = false)
    private boolean isAgent = false;

    @Column(name = "agent_code", unique = true)
    private String agentCode; // Optional, if you want custom agent identifiers

    @Transient
    private BigDecimal lastTransactionAmount;

    public void increaseFraudScore(int increment) {
        this.fraudScore += increment;
    }

}

