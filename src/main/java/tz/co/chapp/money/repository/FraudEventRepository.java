package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.FraudEvent;

public interface FraudEventRepository extends JpaRepository<FraudEvent, Long> {
}

