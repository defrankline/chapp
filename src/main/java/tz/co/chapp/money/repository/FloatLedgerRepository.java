package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.FloatLedger;

public interface FloatLedgerRepository extends JpaRepository<FloatLedger, Long> {
}

