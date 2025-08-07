package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.AdminFloatRequest;
import tz.co.chapp.money.dto.AdminMintRequest;
import tz.co.chapp.money.service.AdminWalletService;

@RestController
@RequestMapping("/api/v1/admin/wallets")
@RequiredArgsConstructor
public class AdminWalletController {

    private final AdminWalletService adminWalletService;

    @PostMapping("/mint")
    public ResponseEntity<?> mint(@RequestBody AdminMintRequest request) {
        return ResponseEntity.ok(adminWalletService.mint(request));
    }

    @PostMapping("/float")
    public ResponseEntity<?> floatToAgent(@RequestBody AdminFloatRequest request) {
        return ResponseEntity.ok(adminWalletService.sendFloatToAgent(request));
    }

    @PostMapping("/{id}/freeze")
    public ResponseEntity<?> freeze(@PathVariable Long id) {
        return ResponseEntity.ok(adminWalletService.freezeWallet(id));
    }

    @PostMapping("/{id}/unfreeze")
    public ResponseEntity<?> unfreeze(@PathVariable Long id) {
        return ResponseEntity.ok(adminWalletService.unfreezeWallet(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getCirculationStats() {
        return ResponseEntity.ok(adminWalletService.getCirculationStats());
    }
}

