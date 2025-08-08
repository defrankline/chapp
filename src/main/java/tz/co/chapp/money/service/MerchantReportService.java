package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.MerchantSummaryResponse;
import tz.co.chapp.money.entity.ChapMoneyTransaction;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.entity.Wallet;
import tz.co.chapp.money.enums.TransactionStatus;
import tz.co.chapp.money.repository.ChapMoneyTransactionRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantReportService {

    private final WalletRepository walletRepo;
    private final ChapMoneyTransactionRepository txnRepo;

    public MerchantSummaryResponse getSummary(User merchant) {
        Wallet wallet = walletRepo.findByUser(merchant)
                .orElseThrow(() -> new RuntimeException("Merchant wallet not found"));

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime weekStart = LocalDate.now().minusDays(7).atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        BigDecimal todayTotal = txnRepo.sumReceivedByWalletSince(wallet.getId(), todayStart)
                .orElse(BigDecimal.ZERO);

        BigDecimal weekTotal = txnRepo.sumReceivedByWalletSince(wallet.getId(), weekStart)
                .orElse(BigDecimal.ZERO);

        BigDecimal monthTotal = txnRepo.sumReceivedByWalletSince(wallet.getId(), monthStart)
                .orElse(BigDecimal.ZERO);

        return MerchantSummaryResponse.builder()
                .merchantName(merchant.getFullName())
                .walletBalance(wallet.getBalance())
                .todaySales(todayTotal)
                .weekSales(weekTotal)
                .monthSales(monthTotal)
                .build();
    }

    public List<ChapMoneyTransaction> getTransactions(User merchant) {
        Wallet wallet = walletRepo.findByUser(merchant)
                .orElseThrow(() -> new RuntimeException("Merchant wallet not found"));

        return txnRepo.findByDestinationWalletAndStatusOrderByCreatedAtDesc(
                wallet,
                TransactionStatus.SUCCESS
        );
    }

    public BigDecimal getRevenue(User merchant, LocalDate from, LocalDate to) {
        Wallet wallet = walletRepo.findByUser(merchant)
                .orElseThrow(() -> new RuntimeException("Merchant wallet not found"));

        return txnRepo.sumReceivedByWalletBetween(
                wallet.getId(),
                from.atStartOfDay(),
                to.plusDays(1).atStartOfDay()
        ).orElse(BigDecimal.ZERO);
    }
}

