package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.AuditLog;
import tz.co.chapp.money.repository.AuditLogRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository repo;

    public void log(String phone, String event, String description, String ip, String agent) {
        AuditLog log = AuditLog.builder()
                .actor(phone)
                .event(event)
                .description(description)
                .ipAddress(ip)
                .userAgent(agent)
                .timestamp(LocalDateTime.now())
                .build();

        repo.save(log);
    }

    public List<AuditLog> findAll() {
        return repo.findAllByOrderByTimestampDesc();
    }

    public List<AuditLog> findByActor(String phone) {
        return repo.findByActorOrderByTimestampDesc(phone);
    }

    public List<AuditLog> search(String actor, String event, LocalDate from, LocalDate to) {
        return repo.search(actor, event, from, to);
    }

}

