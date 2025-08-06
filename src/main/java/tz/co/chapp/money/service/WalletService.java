package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.entity.WalletTransaction;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.enums.TransactionType;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.repository.WalletTransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final WalletTransactionRepository txnRepo;
    private final RewardService rewardService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    public BigDecimal getBalance() {
        Wallet wallet = walletRepo.findByUser(getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return wallet.getBalance();
    }

    @Transactional
    @PreAuthorize("hasAuthority('WALLET_TRANSFER')")
    public void transfer(Long toUserId, BigDecimal amount, String reason) {
        User fromUser = getCurrentUser();
        User toUser = userRepo.findById(toUserId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Wallet fromWallet = walletRepo.findByUser(fromUser)
                .orElseThrow(() -> new RuntimeException("Sender wallet missing"));

        Wallet toWallet = walletRepo.findByUser(toUser)
                .orElseThrow(() -> new RuntimeException("Receiver wallet missing"));

        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // Debit sender
        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        walletRepo.save(fromWallet);

        txnRepo.save(WalletTransaction.builder()
                .wallet(fromWallet)
                .amount(amount)
                .type(TransactionType.DEBIT)
                .status(TransactionStatus.SUCCESS)
                .description(reason != null ? reason : "Wallet transfer to " + toUser.getPhone())
                .timestamp(LocalDateTime.now())
                .build());

        // Credit receiver
        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepo.save(toWallet);

        txnRepo.save(WalletTransaction.builder()
                .wallet(toWallet)
                .amount(amount)
                .type(TransactionType.CREDIT)
                .status(TransactionStatus.SUCCESS)
                .description(reason != null ? reason : "Wallet transfer from " + fromUser.getPhone())
                .timestamp(LocalDateTime.now())
                .build());

        rewardService.earn(
                BigDecimal.valueOf(10), // or dynamic logic: 1% of topup?
                "Reward for transfer"
        );

    }

    public List<WalletTransaction> getTransactions() {
        Wallet wallet = walletRepo.findByUser(getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return txnRepo.findByWalletOrderByTimestampDesc(wallet);
    }
}

