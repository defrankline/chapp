package tz.co.chapp.money.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bill_providers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BillProvider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // e.g., "LUKU", "DSTV", "DAWASCO"

    @Column(nullable = false)
    private String name; // e.g., "Tanesco - LUKU"

    private boolean active = true;

    private String logoUrl; // optional for mobile app
}

