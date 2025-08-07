package tz.co.chapp.money.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "webhook_endpoints")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String url;

    private String eventType; // e.g. "WALLET_TRANSFER", "BILL_PAID"

    @ManyToOne
    private Merchant merchant;

    private String secret; // used for HMAC-SHA256 signature

    private boolean active = true;

    private LocalDateTime createdAt;
}

