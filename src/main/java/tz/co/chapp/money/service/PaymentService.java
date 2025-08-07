package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.BillPaymentRequest;
import tz.co.chapp.money.dto.PaymentRequest;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.PaymentTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.PaymentType;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.PaymentTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.util.TxnRefGenerator;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final WalletRepository walletRepo;
    private final PaymentTransactionRepository paymentRepo;
    private final TransactionService transactionService;
    private final WebhookService webhookService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Transactional
    public PaymentTransaction processPurchase(PaymentRequest req) {
        User user = getCurrentUser();

        Wallet source = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not configured"));

        // 💸 Transfer funds to SYSTEM (as merchant sink)
        ChapMoneyTransaction txn = transactionService.transfer(
                source,
                systemWallet,
                req.getAmount(),
                req.getDescription() != null ? req.getDescription() : "Purchase"
        );

        // 🧾 Record payment intent
        PaymentTransaction paymentTxn = PaymentTransaction.builder()
                .wallet(source)
                .amount(req.getAmount())
                .receiver(req.getReceiver())
                .description(req.getDescription())
                .type(PaymentType.PURCHASE)
                .reference(txn.getReference())
                .status(TransactionStatus.SUCCESS) // assume instant success for now
                .timestamp(LocalDateTime.now())
                .build();

        paymentTxn = paymentRepo.save(paymentTxn);

        // 📡 Trigger webhook (if any)
        webhookService.fire("PAYMENT_PURCHASE", txn.getReference(), paymentTxn);

        return paymentTxn;
    }

    @Transactional
    public PaymentTransaction processBillPayment(BillPaymentRequest req) {
        User user = getCurrentUser();

        Wallet source = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not configured"));

        // ✅ Reference logic: use given or generate one
        String ref = (req.getReference() != null && !req.getReference().isBlank())
                ? req.getReference()
                : TxnRefGenerator.generate();

        // 💸 Debit user → credit system wallet
        ChapMoneyTransaction txn = transactionService.transfer(
                source,
                systemWallet,
                req.getAmount(),
                "Bill payment to " + req.getProviderCode() + " for account " + req.getAccountNumber()
        );

        // 🧾 Save bill payment transaction
        PaymentTransaction paymentTxn = PaymentTransaction.builder()
                .wallet(source)
                .amount(req.getAmount())
                .receiver(req.getProviderCode())
                .description("Bill payment for account " + req.getAccountNumber())
                .type(PaymentType.BILL)
                .reference(ref)
                .status(TransactionStatus.PENDING) // May change to SUCCESS on callback
                .timestamp(LocalDateTime.now())
                .build();

        paymentTxn = paymentRepo.save(paymentTxn);

        // 📡 Fire webhook for bill payment
        webhookService.fire("PAYMENT_BILL", ref, paymentTxn);

        return paymentTxn;
    }

}
