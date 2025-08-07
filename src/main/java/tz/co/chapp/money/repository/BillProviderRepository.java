package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.BillProvider;

import java.util.Optional;

public interface BillProviderRepository extends JpaRepository<BillProvider, Long> {
    Optional<BillProvider> findByCode(String code);
}

