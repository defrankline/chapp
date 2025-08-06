package tz.co.chapp.money.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tz.co.chapp.money.entity.PromoRewardConfig;

import java.time.Instant;
import java.util.Optional;

public interface PromoRewardConfigRepository extends JpaRepository<PromoRewardConfig, Long> {
    Optional<PromoRewardConfig> findFirstByTypeAndStartAtBeforeAndEndAtAfter(String type, Instant now1, Instant now2);
}

