package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.DarajaCallback;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.FloatTxnType;
import tz.co.chapp.money.enums.WalletType;
import tz.co.chapp.money.repository.PaymentTransactionRepository;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TopUpService {

    private final WalletRepository walletRepo;
    private final UserRepository userRepo;
    private final TransactionService transactionService;
    private final RewardService rewardService;
    private final DarajaClient darajaClient;
    private final SystemConfigService configService;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final FloatLedgerService floatLedgerService;

    public String initiateTopup(String phone, BigDecimal amount) {
        // 🔁 Generate internal transaction ID (optional if Daraja gives one)
        String transactionId = "TOPUP-" + UUID.randomUUID();

        System.out.printf("🔁 Initiating STK push to %s for %s TZS (txnId: %s)%n", phone, amount, transactionId);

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

        // ✅ Extract info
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

        if (phone == null || receipt == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid callback data");
        }

        // ✅ User lookup
        User user = userRepo.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("Phone not registered"));

        Wallet userWallet = walletRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        Wallet systemWallet = walletRepo.findByType(WalletType.SYSTEM)
                .orElseThrow(() -> new RuntimeException("System wallet missing"));

        // ✅ Limit check
        validateDailyTopUp(user, amount);

        // ✅ Float record
        floatLedgerService.record(
                FloatTxnType.INFLOW,
                amount,
                "VODACOM",
                receipt,
                "Top-up via STK push"
        );

        // ✅ Transfer from system to user
        transactionService.transfer(
                systemWallet,
                userWallet,
                amount,
                "Top-up via M-Pesa (Receipt: " + receipt + ")"
        );

        // ✅ Reward user
        rewardService.earnForUser(user, BigDecimal.valueOf(5), "Top-up bonus");

        System.out.printf("✅ Top-up complete: %s TZS → %s (Receipt: %s)\n", amount, phone, receipt);
    }

    private void validateDailyTopUp(User user, BigDecimal amount) {
        BigDecimal limit = configService.getDecimal("WALLET_TOPUP_DAILY_LIMIT", BigDecimal.valueOf(1_000_000));
        BigDecimal totalToday = paymentTransactionRepository.sumTopUpsToday(user.getId()).orElse(BigDecimal.ZERO);

        if (totalToday.add(amount).compareTo(limit) > 0) {
            throw new RuntimeException("🚫 Daily top-up limit exceeded. Max allowed: " + limit + " TZS");
        }
    }
}
