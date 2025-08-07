package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.DarajaCallback;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TopUpService {

    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final TransactionService transactionService;
    private final RewardService rewardService;
    private final DarajaClient darajaClient;

    public String initiateTopup(String phone, BigDecimal amount) {
        // Here you call M-Pesa STK API or simulate one (DarajaClient)
        String transactionId = "TOPUP-" + java.util.UUID.randomUUID();
        System.out.printf("🔁 Simulating STK push to %s for amount %s (txnId: %s)%n", phone, amount, transactionId);
        darajaClient.sendStkPush(phone, amount, transactionId, "Wallet top-up");
        return transactionId;
    }

    @Transactional
    public void handleDarajaCallback(DarajaCallback payload) {
        DarajaCallback.StkCallback stk = payload.getBody().getStkCallback();

        if (stk.getResultCode() != 0) {
            System.out.printf("❌ STK Failed: %s\n", stk.getResultDesc());
            return;
        }

        // Extract values
        BigDecimal amount = BigDecimal.ZERO;
        String receipt = null;
        String phone = null;

        for (DarajaCallback.Item item : stk.getCallbackMetadata().getItem()) {
            switch (item.getName()) {
                case "Amount" -> amount = new BigDecimal(item.getValue().toString());
                case "MpesaReceiptNumber" -> receipt = item.getValue().toString();
                case "PhoneNumber" -> phone = item.getValue().toString();
            }
        }

        if (phone == null || amount.compareTo(BigDecimal.ZERO) <= 0 || receipt == null) {
            throw new RuntimeException("Invalid callback data");
        }

        // ✅ Lookup wallet
        User user = userRepo.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Phone not registered"));

        Wallet wallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // ✅ Credit wallet using unified ledger
        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet missing"));

        transactionService.transfer(
                systemWallet,
                wallet,
                amount,
                "Top-up via M-Pesa (" + receipt + ")"
        );

        // ✅ Optional: reward bonus
        rewardService.earnForUser(user, BigDecimal.valueOf(5), "Top-up bonus");

        System.out.printf("✅ STK Top-up successful: %s TZS by %s (Ref: %s)\n", amount, phone, receipt);
    }

}

