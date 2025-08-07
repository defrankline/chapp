package tz.co.chapp.money.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.dto.MerchantApplicationRequest;
import tz.co.chapp.money.entity.LoyaltyRedemption;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.entity.MerchantTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.LoyaltyRedemptionRepository;
import tz.co.chapp.money.repository.MerchantRepository;
import tz.co.chapp.money.repository.MerchantTransactionRepository;
import tz.co.chapp.money.service.MerchantService;
import tz.co.chapp.money.util.QRCodeUtil;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final MerchantRepository merchantRepo;
    private final MerchantTransactionRepository merchantTxnRepo;
    private final LoyaltyRedemptionRepository redemptionRepo;

    @GetMapping("/transactions")
    public ResponseEntity<?> merchantTxns() {
        User merchantUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Merchant merchant = merchantRepo.findByUser(merchantUser)
                .orElseThrow(() -> new RuntimeException("Not a merchant"));

        List<MerchantTransaction> txns = merchantTxnRepo.findByMerchantOrderByTimestampDesc(merchant);

        return ResponseEntity.ok(txns);
    }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateMerchantQr() throws Exception {
        User merchantUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Merchant merchant = merchantRepo.findByUser(merchantUser)
                .orElseThrow(() -> new RuntimeException("Not a merchant"));

        String payload = new ObjectMapper().writeValueAsString(Map.of(
                "type", "MERCHANT",
                "merchantId", merchant.getId()
        ));

        byte[] qrBytes = QRCodeUtil.generateQRCode(payload, 400, 400);

        return ResponseEntity.ok(qrBytes);
    }


    /**
     * Allow merchants to generate payment-linked QR (with amount):
     */
    @GetMapping(value = "/qr-dynamic", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generateDynamicQr(@RequestParam BigDecimal amount, @RequestParam(required = false) String reason) throws Exception {
        User merchantUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Merchant merchant = merchantRepo.findByUser(merchantUser)
                .orElseThrow(() -> new RuntimeException("Not a merchant"));

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "MERCHANT");
        payload.put("merchantId", merchant.getId());
        payload.put("amount", amount);
        if (reason != null) payload.put("reason", reason);

        byte[] qrBytes = QRCodeUtil.generateQRCode(
                new ObjectMapper().writeValueAsString(payload),
                400, 400
        );

        return ResponseEntity.ok(qrBytes);
    }


    @PostMapping("/apply")
    public ResponseEntity<String> apply(@RequestBody MerchantApplicationRequest req) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        merchantService.apply(req, user);
        return ResponseEntity.ok("✅ Merchant application submitted");
    }

    @GetMapping("/my")
    public ResponseEntity<List<Merchant>> myMerchants() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(merchantService.getMyMerchants(user));
    }

    @GetMapping("/loyalty-redemptions")
    public ResponseEntity<List<LoyaltyRedemption>> loyaltyRedemptions() {
        User user = getCurrentUser();
        Merchant merchant = merchantRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Not a merchant"));

        return ResponseEntity.ok(redemptionRepo.findByMerchant(merchant));
    }
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}

