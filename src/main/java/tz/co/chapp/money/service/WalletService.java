package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.entity.WalletTransaction;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;
import tz.co.chapp.money.repository.WalletTransactionRepository;

import java.math.BigDecimal;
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

    public List<WalletTransaction> getTransactions() {
        Wallet wallet = walletRepo.findByUser(getCurrentUser())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return txnRepo.findByWalletOrderByTimestampDesc(wallet);
    }
}

