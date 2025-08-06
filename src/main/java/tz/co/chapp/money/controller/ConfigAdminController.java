package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.service.SystemConfigService;

@RestController
@RequestMapping("/api/v1/admin/config")
@RequiredArgsConstructor
public class ConfigAdminController {

    private final SystemConfigService configService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN_CONFIG_WRITE')")
    public ResponseEntity<?> set(@RequestParam String key, @RequestParam String value) {
        configService.set(key, value);
        return ResponseEntity.ok("Updated config: " + key);
    }
}

