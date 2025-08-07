package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.co.chapp.money.dto.MerchantApplicationRequest;
import tz.co.chapp.money.entity.*;
import tz.co.chapp.money.enums.WalletStatus;
import tz.co.chapp.money.repository.MerchantRepository;
import tz.co.chapp.money.repository.MerchantTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepo;
    private final MerchantTransactionRepository merchantTxnRepo;
    private final WalletRepository walletRepo;
    private final TransactionService transactionService;

    @Transactional
    public MerchantTransaction payMerchant(Long merchantId, BigDecimal amount, String reason, User payer) {
        Merchant merchant = merchantRepo.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        if (!merchant.isActive()) throw new RuntimeException("Merchant not active");

        Wallet payerWallet = walletRepo.findByUser(payer)
                .orElseThrow(() -> new RuntimeException("Your wallet not found"));

        Wallet merchantWallet = walletRepo.findByUser(merchant.getUser())
                .orElseThrow(() -> new RuntimeException("Merchant wallet not found"));

        ChapMoneyTransaction txn = transactionService.transfer(
                payerWallet,
                merchantWallet,
                amount,
                reason != null ? reason : "Payment to " + merchant.getBusinessName()
        );

        MerchantTransaction merchantTxn = MerchantTransaction.builder()
                .merchant(merchant)
                .payer(payer)
                .amount(amount)
                .reason(reason)
                .reference(txn.getReference())
                .timestamp(LocalDateTime.now())
                .build();

        return merchantTxnRepo.save(merchantTxn);
    }

    public void apply(MerchantApplicationRequest request, User user) {
        if (merchantRepo.findByUser(user).isPresent()) {
            throw new RuntimeException("You already applied or are a merchant");
        }

        Merchant merchant = Merchant.builder()
                .user(user)
                .businessName(request.getBusinessName())
                .businessLicense(request.getBusinessLicense())
                .tinNumber(request.getTinNumber())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .address(request.getAddress())
                .logoUrl(request.getLogoUrl())
                .status(MerchantStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        merchantRepo.save(merchant);
    }

    public List<Merchant> getMyMerchants(User user) {
        return merchantRepo.findByUser(user).stream().toList();
    }

    public List<Merchant> getAllPending() {
        return merchantRepo.findAll().stream()
                .filter(m -> m.getStatus() == MerchantStatus.PENDING)
                .toList();
    }

    @Transactional
    public void approve(Long merchantId) {
        Merchant merchant = merchantRepo.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        merchant.setStatus(MerchantStatus.APPROVED);
        merchantRepo.save(merchant);

        // Create wallet if not exists
        if (walletRepo.findByUser(merchant.getUser()).isEmpty()) {
            walletRepo.save(Wallet.builder()
                    .user(merchant.getUser())
                    .balance(BigDecimal.ZERO)
                    .status(WalletStatus.ACTIVE)
                    .build()
            );
        }
    }

    public void reject(Long merchantId, String reason) {
        Merchant merchant = merchantRepo.findById(merchantId)
                .orElseThrow(() -> new RuntimeException("Merchant not found"));

        merchant.setStatus(MerchantStatus.REJECTED);
        // You can log `reason` separately
        merchantRepo.save(merchant);
    }
}
