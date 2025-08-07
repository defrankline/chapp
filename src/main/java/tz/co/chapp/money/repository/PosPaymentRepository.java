package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.PosPayment;

import java.util.Optional;

public interface PosPaymentRepository extends JpaRepository<PosPayment, String> {
    Optional<PosPayment> findByReferenceAndPaidFalse(String reference);
}

