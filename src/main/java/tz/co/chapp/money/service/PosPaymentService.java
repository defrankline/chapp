package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.PosPaymentRequest;
import tz.co.chapp.money.entity.Merchant;
import tz.co.chapp.money.entity.PosPayment;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.MerchantRepository;
import tz.co.chapp.money.repository.PosPaymentRepository;
import tz.co.chapp.money.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PosPaymentService {

    private final MerchantRepository merchantRepo;
    private final PosPaymentRepository posPaymentRepo;
    private final NotificationService notificationService;
    private final UserRepository userRepo;

    public String createRequest(PosPaymentRequest request) {
        Merchant merchant = merchantRepo.findById(request.getMerchantId())
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        String ref = UUID.randomUUID().toString();

        PosPayment payment = PosPayment.builder()
                .reference(ref)
                .merchant(merchant)
                .customerPhone(request.getCustomerPhone())
                .amount(request.getAmount())
                .reason(request.getReason())
                .paid(false)
                .createdAt(LocalDateTime.now())
                .build();

        posPaymentRepo.save(payment);

        // 🔥 Notify user if we have their FCM token
        Optional<User> customerOpt = userRepo.findByPhone(request.getCustomerPhone());

        customerOpt.ifPresent(user -> {
            if (user.getFcmToken() != null) {
                Map<String, String> data = Map.of(
                        "reference", ref,
                        "amount", request.getAmount().toString(),
                        "merchantName", merchant.getBusinessName(),
                        "reason", request.getReason() != null ? request.getReason() : "Payment request"
                );

                notificationService.sendPushNotification(
                        user.getFcmToken(),
                        "💰 Payment Request",
                        "Merchant " + merchant.getBusinessName() + " requested payment of " + request.getAmount(),
                        data
                );
            }
        });

        return ref;
    }

}

