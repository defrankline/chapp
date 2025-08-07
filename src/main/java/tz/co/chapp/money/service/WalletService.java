package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final TransactionService transactionService;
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

        transactionService.transfer(fromWallet, toWallet, amount, reason);

        rewardService.earn(BigDecimal.valueOf(10), "Reward for transfer");
    }

}

