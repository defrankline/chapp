package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.entity.AuditLog;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.service.AuditLogService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditLogsController {

    private final AuditLogService auditLogService;

    // ✅ Admin: View all logs
    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getAllLogs() {
        return ResponseEntity.ok(auditLogService.findAll());
    }

    // ✅ Logged-in user: View own logs
    @GetMapping("/logs/me")
    public ResponseEntity<List<AuditLog>> getMyLogs() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(auditLogService.findByActor(currentUser.getPhone()));
    }

    // ✅ Search with filters
    @GetMapping("/search")
    public ResponseEntity<List<AuditLog>> searchLogs(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String event,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        return ResponseEntity.ok(auditLogService.search(actor, event, from, to));
    }
}
