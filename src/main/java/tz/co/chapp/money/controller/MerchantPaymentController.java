package tz.co.chapp.money.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.MerchantPaymentRequest;
import tz.co.chapp.money.entity.MerchantTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.service.MerchantService;

@RestController
@RequestMapping("/api/v1/pay")
@RequiredArgsConstructor
public class MerchantPaymentController {

    private final MerchantService merchantService;

    @PostMapping("/merchant")
    public ResponseEntity<?> payMerchant(@RequestBody MerchantPaymentRequest request) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        MerchantTransaction txn = merchantService.payMerchant(
                request.getMerchantId(),
                request.getAmount(),
                request.getReason(),
                user
        );

        return ResponseEntity.ok("✅ Payment sent to " + txn.getMerchant().getBusinessName() + " (Ref: " + txn.getReference() + ")");
    }
}

