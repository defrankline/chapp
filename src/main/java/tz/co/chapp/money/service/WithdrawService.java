package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.DarajaB2CCallback;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.FloatTxnType;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.PaymentTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WithdrawService {

    private final WalletRepository walletRepo;
    private final TransactionService transactionService;
    private final ChapMoneyTransactionRepository txnRepo;
    private final DarajaClient darajaClient;
    private final SystemConfigService configService;
    private final PaymentTransactionRepository paymentTransactionRepo;
    private final FloatLedgerService floatLedgerService;

    @Transactional
    public String initiateWithdrawal(String phone, BigDecimal amount, String reason) {
        User user = getCurrentUser();

        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not found"));

        validateDailyWithdrawal(user, amount);

        ChapMoneyTransaction txn = transactionService.transfer(
                userWallet,
                systemWallet,
                amount,
                reason != null ? reason : "Withdrawal to " + phone
        );

        // ✅ Send B2C to Vodacom
        darajaClient.sendB2C(
                phone,
                amount,
                txn.getReference(),  // OriginatorConversationID
                txn.getDescription() // Optional description
        );

        System.out.printf("📤 Withdrawal initiated to %s (ref: %s, amt: %s)\n", phone, txn.getReference(), amount);

        return txn.getReference();
    }

    @Transactional
    public void handleWithdrawalWebhook(String reference, String status, String phone) {
        ChapMoneyTransaction txn = txnRepo.findByReference(reference)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + reference));

        if (txn.getStatus() == TransactionStatus.SUCCESS) {
            System.out.println("⚠️ Duplicate webhook ignored for ref: " + reference);
            return;
        }

        if ("SUCCESS".equalsIgnoreCase(status)) {
            txn.setStatus(TransactionStatus.SUCCESS);
            txn.setDescription("Withdrawal completed to " + phone);
            txnRepo.save(txn);

            floatLedgerService.record(
                    FloatTxnType.OUTFLOW,
                    txn.getAmount(),
                    "VODACOM",
                    reference,
                    "Withdrawal sent via webhook"
            );

            System.out.printf("✅ Withdrawal successful: %s (ref: %s)\n", phone, reference);
        } else {
            Wallet from = txn.getDestinationWallet();
            Wallet to = txn.getSourceWallet();

            transactionService.transfer(
                    from,
                    to,
                    txn.getAmount(),
                    "Reversal: Withdrawal failed (" + reference + ")"
            );

            txn.setStatus(TransactionStatus.FAILED);
            txn.setDescription("Withdrawal failed to " + phone + ", amount reversed");
            txnRepo.save(txn);

            System.out.printf("❌ Withdrawal failed and reversed: %s TZS (ref: %s)\n", txn.getAmount(), reference);
        }
    }

    @Transactional
    public void handleB2CCallback(DarajaB2CCallback callback) {
        var result = callback.getResult();
        String reference = result.getOriginatorConversationID();

        ChapMoneyTransaction txn = txnRepo.findByReference(reference)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + reference));

        if (txn.getStatus() == TransactionStatus.SUCCESS) {
            System.out.println("⚠️ Duplicate B2C callback ignored for ref: " + reference);
            return;
        }

        if (result.getResultCode() == 0) {
            txn.setStatus(TransactionStatus.SUCCESS);
            txn.setDescription("Withdrawal complete: " + result.getTransactionID());
            txnRepo.save(txn);

            floatLedgerService.record(
                    FloatTxnType.OUTFLOW,
                    txn.getAmount(),
                    "VODACOM",
                    reference,
                    "Withdrawal sent via B2C callback"
            );

            System.out.printf("✅ B2C success: %s (%s)\n", txn.getAmount(), txn.getReference());
        } else {
            Wallet from = txn.getDestinationWallet();
            Wallet to = txn.getSourceWallet();

            transactionService.transfer(
                    from,
                    to,
                    txn.getAmount(),
                    "Reversal: B2C failed (" + reference + ")"
            );

            txn.setStatus(TransactionStatus.FAILED);
            txn.setDescription("Withdrawal failed: " + result.getResultDesc());
            txnRepo.save(txn);

            System.out.printf("❌ B2C failed. Amount reversed: %s (%s)\n", txn.getAmount(), txn.getReference());
        }
    }

    private void validateDailyWithdrawal(User user, BigDecimal amount) {
        BigDecimal limit = configService.getDecimal("WALLET_WITHDRAW_DAILY_LIMIT", BigDecimal.valueOf(300_000));
        BigDecimal totalToday = paymentTransactionRepo.sumWithdrawalsToday(user.getId()).orElse(BigDecimal.ZERO);

        if (totalToday.add(amount).compareTo(limit) > 0) {
            throw new RuntimeException("🚫 Daily withdrawal limit exceeded. Max allowed: " + limit + " TZS");
        }
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
