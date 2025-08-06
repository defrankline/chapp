package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.PromoRewardConfig;
import tz.co.chapp.money.repository.PromoRewardConfigRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PromoRewardService {

    private final PromoRewardConfigRepository promoRepo;

    public Optional<BigDecimal> getActivePromoBonus(String type) {
        return promoRepo.findFirstByTypeAndStartAtBeforeAndEndAtAfter(type, Instant.now(), Instant.now())
                .map(PromoRewardConfig::getBonus);
    }
}

