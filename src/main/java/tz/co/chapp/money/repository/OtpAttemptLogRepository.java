package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tz.co.chapp.money.entity.OtpAttemptLog;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OtpAttemptLogRepository extends JpaRepository<OtpAttemptLog, Long> {
    List<OtpAttemptLog> findAllByPhoneAndTimestampAfter(String phone, LocalDateTime since);
}

