package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FloatWalletService {

    private final WalletRepository walletRepo;
    private final ChapMoneyTransactionRepository txnRepo;
    private final TransactionService transactionService;
    private final UserRepository userRepo;

    private Wallet getSystemWallet() {
        return walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not found"));
    }

    private Wallet getAgentFloatWallet(User user) {
        return walletRepo.findByUserAndType(user, WalletType.FLOAT)
                .orElseThrow(() -> new RuntimeException("Agent float wallet not found"));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @Transactional
    public ChapMoneyTransaction depositToAgent(Long agentId, BigDecimal amount, String reason) {
        User agent = userRepo.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Wallet floatWallet = walletRepo.findByUserAndType(agent, WalletType.FLOAT)
                .orElseThrow(() -> new RuntimeException("Agent float wallet not found"));

        Wallet systemWallet = getSystemWallet();

        return transactionService.transfer(
                systemWallet,
                floatWallet,
                amount,
                reason != null ? reason : "Float deposit to agent"
        );
    }


    @Transactional
    public ChapMoneyTransaction withdrawFromAgent(Long agentId, BigDecimal amount, String reason) {
        User agent = userRepo.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        Wallet floatWallet = walletRepo.findByUserAndType(agent, WalletType.FLOAT)
                .orElseThrow(() -> new RuntimeException("Agent float wallet not found"));

        Wallet systemWallet = getSystemWallet();

        if (floatWallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Agent float wallet has insufficient balance");
        }

        return transactionService.transfer(
                floatWallet,
                systemWallet,
                amount,
                reason != null ? reason : "Agent float withdrawal"
        );
    }

    public BigDecimal getFloatBalance() {
        User user = getCurrentUser();
        return getAgentFloatWallet(user).getBalance();
    }

    public List<ChapMoneyTransaction> getFloatTransactions() {
        User user = getCurrentUser();
        Wallet floatWallet = getAgentFloatWallet(user);
        return txnRepo.findBySourceWalletOrDestinationWalletOrderByCreatedAtDesc(floatWallet, floatWallet);
    }

    @Transactional
    public ChapMoneyTransaction transferFloatToUser(Long userWalletId, BigDecimal amount, String description) {
        User agent = getCurrentUser();
        Wallet agentFloat = getAgentFloatWallet(agent);
        Wallet userWallet = walletRepo.findById(userWalletId)
                .orElseThrow(() -> new RuntimeException("User wallet not found"));

        return transactionService.transfer(
                agentFloat,
                userWallet,
                amount,
                description != null ? description : "Agent float → User"
        );
    }
}

