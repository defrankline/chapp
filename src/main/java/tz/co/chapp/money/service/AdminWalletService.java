package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.AdminFloatRequest;
import tz.co.chapp.money.dto.AdminMintRequest;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.WalletRepository;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminWalletService {

    private final WalletRepository walletRepo;
    private final TransactionService transactionService;

    private Wallet getSystemWallet() {
        return walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet not configured"));
    }

    @Transactional
    public String mint(AdminMintRequest request) {
        Wallet systemWallet = getSystemWallet();
        Wallet destination = walletRepo.findById(request.getDestinationWalletId())
                .orElseThrow(() -> new RuntimeException("Destination wallet not found"));

        // Mint = SYSTEM → USER
        transactionService.transfer(systemWallet, destination, request.getAmount(), request.getReason());

        return "✅ Minted " + request.getAmount() + " to wallet ID " + destination.getId();
    }

    @Transactional
    public String sendFloatToAgent(AdminFloatRequest request) {
        Wallet systemWallet = getSystemWallet();
        Wallet agentWallet = walletRepo.findById(request.getAgentWalletId())
                .orElseThrow(() -> new RuntimeException("Agent wallet not found"));

        if (agentWallet.getType() != WalletType.AGENT) {
            throw new RuntimeException("Target wallet is not an agent");
        }

        transactionService.transfer(systemWallet, agentWallet, request.getAmount(), request.getReason());

        return "✅ Floated " + request.getAmount() + " to agent wallet ID " + agentWallet.getId();
    }

    @Transactional
    public String freezeWallet(Long walletId) {
        Wallet wallet = walletRepo.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setFrozen(true);
        walletRepo.save(wallet);

        return "🔒 Wallet ID " + walletId + " frozen.";
    }

    @Transactional
    public String unfreezeWallet(Long walletId) {
        Wallet wallet = walletRepo.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setFrozen(false);
        walletRepo.save(wallet);

        return "✅ Wallet ID " + walletId + " unfrozen.";
    }

    public Map<String, Object> getCirculationStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("total_user_wallets", walletRepo.countByType(WalletType.USER));
        stats.put("total_merchant_wallets", walletRepo.countByType(WalletType.MERCHANT));
        stats.put("total_agent_wallets", walletRepo.countByType(WalletType.AGENT));
        stats.put("total_system_wallets", walletRepo.countByType(WalletType.SYSTEM));

        stats.put("user_balance_sum", walletRepo.sumBalanceByType(WalletType.USER));
        stats.put("agent_balance_sum", walletRepo.sumBalanceByType(WalletType.AGENT));
        stats.put("system_balance", walletRepo.sumBalanceByType(WalletType.SYSTEM));

        return stats;
    }
}

