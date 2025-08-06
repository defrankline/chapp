package tz.co.chapp.money.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.RedeemRequest;
import tz.co.chapp.money.service.RewardService;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @PostMapping("/redeem")
    public ResponseEntity<String> redeem(@Valid @RequestBody RedeemRequest request) {
        rewardService.redeem(request.getPoints(), request.getReason());
        return ResponseEntity.ok("Redeemed successfully");
    }

    @GetMapping("/points")
    public ResponseEntity<BigDecimal> getPoints() {
        return ResponseEntity.ok(rewardService.getPoints());
    }
}

