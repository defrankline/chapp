package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.FloatLedger;
import tz.co.chapp.money.enums.FloatTxnType;
import tz.co.chapp.money.repository.FloatLedgerRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FloatLedgerService {

    private final FloatLedgerRepository ledgerRepo;

    public void record(FloatTxnType type, BigDecimal amount, String source, String reference, String desc) {
        ledgerRepo.save(FloatLedger.builder()
                .type(type)
                .amount(amount)
                .source(source)
                .reference(reference)
                .description(desc)
                .timestamp(LocalDateTime.now())
                .build()
        );
    }
}

