package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.dto.OtpLogMessage;
import tz.co.chapp.money.entity.OtpAttemptLog;
import tz.co.chapp.money.messaging.OtpLogProducer;
import tz.co.chapp.money.repository.OtpAttemptLogRepository;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class OtpAuditService {

    private final OtpAttemptLogRepository logRepo;
    private final OtpLogProducer otpLogProducer;

    private static final int MAX_FAILS = 5;
    private static final int LOCK_MINUTES = 30;

    public void logAttempt(String phone, String ip, boolean success, String reason) {
        var log = OtpAttemptLog.builder()
                .phone(phone)
                .ip(ip)
                .status(success ? "SUCCESS" : "FAILURE")
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .build();

        logRepo.save(log);

        otpLogProducer.send(
                OtpLogMessage.builder()
                        .phone(log.getPhone())
                        .ip(log.getIp())
                        .status(log.getStatus())
                        .reason(log.getReason())
                        .timestamp(log.getTimestamp())
                        .build()
        );
    }


    public boolean isLocked(String phone) {
        LocalDateTime since = LocalDateTime.now().minusSeconds(LOCK_MINUTES * 60);
        List<OtpAttemptLog> recent = logRepo.findAllByPhoneAndTimestampAfter(phone, since);
        long fails = recent.stream().filter(log -> log.getStatus().equals("FAILURE")).count();
        return fails >= MAX_FAILS;
    }
}

