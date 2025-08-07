package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.service.MerchantService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/merchants")
@RequiredArgsConstructor
public class AdminMerchantController {

    private final MerchantService merchantService;

    @GetMapping("/pending")
    public ResponseEntity<List<Merchant>> pending() {
        return ResponseEntity.ok(merchantService.getAllPending());
    }

    @PostMapping("/approve/{id}")
    public ResponseEntity<String> approve(@PathVariable Long id) {
        merchantService.approve(id);
        return ResponseEntity.ok("✅ Merchant approved");
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<String> reject(@PathVariable Long id, @RequestParam String reason) {
        merchantService.reject(id, reason);
        return ResponseEntity.ok("❌ Merchant rejected");
    }
}

