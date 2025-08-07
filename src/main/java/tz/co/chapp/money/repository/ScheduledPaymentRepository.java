package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.ScheduledPayment;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduledPaymentRepository extends JpaRepository<ScheduledPayment, Long> {
    List<ScheduledPayment> findByScheduledForBeforeAndProcessedFalse(LocalDateTime now);
}

