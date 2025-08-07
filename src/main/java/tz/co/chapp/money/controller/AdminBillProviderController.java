package tz.co.chapp.money.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.co.chapp.money.entity.BillProvider;
import tz.co.chapp.money.repository.BillProviderRepository;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bill-providers")
@RequiredArgsConstructor
public class AdminBillProviderController {

    private final BillProviderRepository billProviderRepo;

    @PostMapping
    public ResponseEntity<BillProvider> create(@RequestBody BillProvider provider) {
        return ResponseEntity.ok(billProviderRepo.save(provider));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BillProvider> update(@PathVariable Long id, @RequestBody BillProvider provider) {
        BillProvider existing = billProviderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill Provider not found"));

        existing.setName(provider.getName());
        existing.setCode(provider.getCode());
        existing.setLogoUrl(provider.getLogoUrl());
        existing.setActive(provider.isActive());

        return ResponseEntity.ok(billProviderRepo.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        billProviderRepo.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<BillProvider>> listAll() {
        return ResponseEntity.ok(billProviderRepo.findAll());
    }
}

