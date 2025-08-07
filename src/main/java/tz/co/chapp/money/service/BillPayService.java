package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.BillPaymentRequest;
import tz.co.chapp.money.dto.BillVerificationRequest;
import tz.co.chapp.money.dto.BillVerificationResponse;
import tz.co.chapp.money.entity.*;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.BillPaymentRepository;
import tz.co.chapp.money.repository.BillProviderRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class BillPayService {

    private final BillPaymentRepository billPaymentRepo;
    private final BillProviderRepository billProviderRepo;
    private final WalletRepository walletRepo;
    private final TransactionService transactionService;
    private final WebhookService webhookService;

    public BillVerificationResponse verify(BillVerificationRequest req) {
        BillProvider provider = billProviderRepo.findByCode(req.getProviderCode())
                .orElseThrow(() -> new RuntimeException("Invalid bill provider: " + req.getProviderCode()));

        return BillVerificationResponse.builder()
                .accountNumber(req.getAccountNumber())
                .customerName("John Magufuli")
                .amountDue(BigDecimal.valueOf(1000))
                .reference(UUID.randomUUID().toString())
                .providerCode(provider.getCode())
                .providerName(provider.getName())
                .build();
    }

    @Transactional
    public String confirm(BillPaymentRequest request, User user) {
        BillProvider provider = billProviderRepo.findByCode(request.getProviderCode())
                .orElseThrow(() -> new RuntimeException("Invalid bill provider"));

        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not found"));

        ChapMoneyTransaction txn = transactionService.transfer(
                userWallet,
                systemWallet,
                request.getAmount(),
                "Bill Payment: " + provider.getName()
        );

        BillPayment bill = billPaymentRepo.save(BillPayment.builder()
                .reference(request.getReference())
                .provider(provider)
                .accountNumber(request.getAccountNumber())
                .customerName("John Magufuli")
                .amount(request.getAmount())
                .user(user)
                .timestamp(LocalDateTime.now())
                .build());

        webhookService.fire("BILL_PAID", bill.getReference(), bill);


        return txn.getReference();
    }

    public List<BillPayment> getUserPayments(User user) {
        return billPaymentRepo.findByUserOrderByTimestampDesc(user);
    }
}


