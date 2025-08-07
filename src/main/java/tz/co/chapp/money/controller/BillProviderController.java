package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.entity.BillProvider;
import tz.co.chapp.money.repository.BillProviderRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bill-providers")
@RequiredArgsConstructor
public class BillProviderController {

    private final BillProviderRepository billProviderRepo;

    @GetMapping
    public ResponseEntity<List<BillProvider>> getActiveProviders() {
        return ResponseEntity.ok(
                billProviderRepo.findAll().stream()
                        .filter(BillProvider::isActive)
                        .toList()
        );
    }
}

