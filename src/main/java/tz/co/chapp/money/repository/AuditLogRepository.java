package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tz.co.chapp.money.entity.AuditLog;

import java.time.LocalDate;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByActorOrderByTimestampDesc(String actor);

    List<AuditLog> findAllByOrderByTimestampDesc();

    @Query("""
        SELECT a FROM AuditLog a 
        WHERE (:actor IS NULL OR a.actor = :actor)
          AND (:event IS NULL OR a.event LIKE %:event%)
          AND (:from IS NULL OR a.timestamp >= :from)
          AND (:to IS NULL OR a.timestamp <= :to)
        ORDER BY a.timestamp DESC
    """)
    List<AuditLog> search(
            @Param("actor") String actor,
            @Param("event") String event,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}

