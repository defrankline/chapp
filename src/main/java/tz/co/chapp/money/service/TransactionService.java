package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.TransactionResponse;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.PaymentType;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.TransactionType;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.util.TxnRefGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final ChapMoneyTransactionRepository txnRepo;
    private final WalletRepository walletRepo;
    private final WebhookService webhookService;
    private final FeeService feeService;
    private final FraudEngineService fraudEngineService;
    private final SystemConfigService configService;

    public ChapMoneyTransaction logTransaction(
            Wallet source,
            Wallet dest,
            BigDecimal amount,
            TransactionType type,
            String description,
            BigDecimal fee
    ) {
        ChapMoneyTransaction txn = ChapMoneyTransaction.builder()
                .sourceWallet(source)
                .destinationWallet(dest)
                .amount(amount)
                .fee(fee)
                .type(type)
                .description(description)
                .status(TransactionStatus.PENDING)
                .reference(UUID.randomUUID().toString())
                .createdAt(LocalDateTime.now())
                .build();

        return txnRepo.save(txn);
    }

    public void markSuccess(ChapMoneyTransaction txn) {
        txn.setStatus(TransactionStatus.SUCCESS);
        txnRepo.save(txn);
    }

    public void markFailed(ChapMoneyTransaction txn) {
        txn.setStatus(TransactionStatus.FAILED);
        txnRepo.save(txn);
    }

    @Transactional
    public ChapMoneyTransaction transfer(Wallet source, Wallet destination, BigDecimal amount, String description) {
        if (source.isFrozen() || destination.isFrozen()) {
            throw new RuntimeException("Wallet is frozen");
        }

        // ✅ Calculate fee before balance validation
        BigDecimal fee = feeService.calculateFee(PaymentType.TRANSFER, amount);
        boolean receiverPays = feeService.isReceiverPaying(PaymentType.TRANSFER, amount);

        BigDecimal senderAmount = receiverPays ? amount : amount.add(fee);
        BigDecimal receiverAmount = receiverPays ? amount.subtract(fee) : amount;

        // ✅ Validate sender can afford total cost
        if (source.getBalance().compareTo(senderAmount) < 0) {
            throw new RuntimeException("Insufficient balance in source wallet");
        }

        // 💸 Debit source
        source.setBalance(source.getBalance().subtract(senderAmount));

        // 💰 Credit destination
        destination.setBalance(destination.getBalance().add(receiverAmount));

        // ✅ Save wallets
        walletRepo.save(source);
        walletRepo.save(destination);

        // 🧾 Record transaction
        ChapMoneyTransaction txn = ChapMoneyTransaction.builder()
                .sourceWallet(source)
                .destinationWallet(destination)
                .amount(amount)
                .fee(fee)
                .type(TransactionType.TRANSFER)
                .description(description != null ? description : "Wallet Transfer")
                .status(TransactionStatus.SUCCESS)
                .reference(TxnRefGenerator.generate())
                .createdAt(LocalDateTime.now())
                .build();

        txn = txnRepo.save(txn);

        // 📡 Fire webhook
        webhookService.fire("WALLET_TRANSFER", txn.getReference(), txn);

        // ✅ Real-time fraud check
        fraudEngineService.checkRapidTransfers(source.getUser());

        fraudEngineService.evaluate(source.getUser(), amount);

        return txn;
    }


    public List<TransactionResponse> getUserTransactionHistory(User user) {
        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        List<ChapMoneyTransaction> txns = txnRepo.findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(wallet, wallet);

        return txns.stream()
                .map(txn -> TransactionResponse.builder()
                        .id(txn.getId())
                        .amount(txn.getAmount())
                        .type(txn.getType())
                        .status(txn.getStatus())
                        .description(txn.getDescription())
                        .reference(txn.getReference())
                        .timestamp(txn.getCreatedAt())
                        .direction(txn.getDestinationWallet().getId().equals(wallet.getId()) ? "IN" : "OUT")
                        .build())
                .toList();
    }

    public List<ChapMoneyTransaction> getTransactionsForCurrentUser() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        return txnRepo.findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(wallet, wallet);
    }

    private void validateDailyTransferLimit(User user, BigDecimal amount) {
        BigDecimal limit = configService.getDecimal("WALLET_TRANSFER_DAILY_LIMIT", BigDecimal.valueOf(500000));

        BigDecimal totalTransferredToday = txnRepo.sumTransfersByUserToday(user.getId())
                .orElse(BigDecimal.ZERO);

        if (totalTransferredToday.add(amount).compareTo(limit) > 0) {
            throw new RuntimeException("Daily transfer limit exceeded. Limit: " + limit + " TZS");
        }
    }


}
