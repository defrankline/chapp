package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.entity.FraudEvent;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.FraudEventRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;


@RestController
@RequestMapping("/api/v1/fraud")
@RequiredArgsConstructor
public class FraudReviewController {

    private final FraudEventRepository fraudEventRepo;
    private final UserRepository userRepo;
    private final WalletRepository walletRepo;

    @PostMapping("/{eventId}/override")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> overrideFraud(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "10") int scoreReduction) {

        FraudEvent event = fraudEventRepo.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.isFalsePositive()) {
            return ResponseEntity.badRequest().body("Already overridden");
        }

        User user = event.getUser();
        event.setFalsePositive(true);
        fraudEventRepo.save(event);

        user.setFraudScore(Math.max(0, user.getFraudScore() - scoreReduction));
        userRepo.save(user);

        // ✅ Unfreeze wallet
        walletRepo.findByUser(user).ifPresent(wallet -> {
            wallet.setFrozen(false);
            walletRepo.save(wallet);
        });

        return ResponseEntity.ok("Fraud event overridden & score adjusted");
    }
}
