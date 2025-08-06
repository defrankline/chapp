package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.BillPaymentRequest;
import tz.co.chapp.money.dto.PaymentRequest;
import tz.co.chapp.money.entity.PaymentTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.PaymentType;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.repository.PaymentTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final WalletRepository walletRepo;
    private final PaymentTransactionRepository paymentRepo;

    @Transactional
    public void processPurchase(PaymentRequest req) {
        User user = getCurrentUser();
        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(req.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        String ref = UUID.randomUUID().toString();

        // Deduct
        wallet.setBalance(wallet.getBalance().subtract(req.getAmount()));
        walletRepo.save(wallet);

        paymentRepo.save(PaymentTransaction.builder()
                .wallet(wallet)
                .amount(req.getAmount())
                .receiver(req.getReceiver())
                .description(req.getDescription())
                .type(PaymentType.PURCHASE)
                .reference(ref)
                .status(TransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .build());

        // TODO: Integrate PSP or simulate success via webhook
    }

    @Transactional
    public void processBillPayment(BillPaymentRequest req) {
        User user = getCurrentUser();
        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(req.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        String ref = UUID.randomUUID().toString();

        wallet.setBalance(wallet.getBalance().subtract(req.getAmount()));
        walletRepo.save(wallet);

        paymentRepo.save(PaymentTransaction.builder()
                .wallet(wallet)
                .amount(req.getAmount())
                .receiver(req.getBillerCode())
                .description("Bill payment for account " + req.getAccountNumber())
                .type(PaymentType.BILL)
                .reference(ref)
                .status(TransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .build());

        // TODO: Forward to biller API / simulate webhook
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}

