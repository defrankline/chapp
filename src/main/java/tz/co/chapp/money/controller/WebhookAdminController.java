package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.entity.WebhookEndpoint;
import tz.co.chapp.money.repository.WebhookEndpointRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin/webhooks")
@RequiredArgsConstructor
public class WebhookAdminController {

    private final WebhookEndpointRepository repo;

    @PostMapping
    public ResponseEntity<WebhookEndpoint> register(@RequestBody WebhookEndpoint endpoint) {
        return ResponseEntity.ok(repo.save(endpoint));
    }

    @GetMapping
    public ResponseEntity<List<WebhookEndpoint>> list() {
        return ResponseEntity.ok(repo.findAll());
    }
}

