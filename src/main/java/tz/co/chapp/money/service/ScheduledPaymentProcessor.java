package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tz.co.chapp.money.entity.ScheduledPayment;
import tz.co.chapp.money.repository.ScheduledPaymentRepository;
import tz.co.chapp.money.repository.WalletRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ScheduledPaymentProcessor {

    private final ScheduledPaymentRepository scheduledRepo;
    private final TransactionService transactionService;
    private final WalletRepository walletRepo;

    @Scheduled(fixedDelay = 60_000) // Run every 60 seconds
    public void processScheduledPayments() {
        List<ScheduledPayment> due = scheduledRepo
                .findByScheduledForBeforeAndProcessedFalse(LocalDateTime.now());

        for (ScheduledPayment payment : due) {
            try {
                // Perform transfer (example assumes internal transfer)
                transactionService.transfer(
                        payment.getWallet(),               // source
                        payment.getDestinationWallet(),   // destination
                        payment.getAmount(),
                        payment.getDescription()
                );
                payment.setProcessed(true);
                scheduledRepo.save(payment);

                System.out.println("✅ Processed scheduled payment: " + payment.getId());

            } catch (Exception ex) {
                System.err.println("❌ Failed to process scheduled payment " + payment.getId() + ": " + ex.getMessage());
            }
        }
    }
}

