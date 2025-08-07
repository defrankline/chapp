package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tz.co.chapp.money.entity.SystemConfig;
import tz.co.chapp.money.repository.SystemConfigRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SystemConfigService {

    private final SystemConfigRepository configRepo;

    public BigDecimal getDecimal(String key, BigDecimal defaultValue) {
        return configRepo.findByKey(key)
                .map(cfg -> new BigDecimal(cfg.getValue()))
                .orElse(defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        return configRepo.findByKey(key)
                .map(cfg -> Integer.parseInt(cfg.getValue()))
                .orElse(defaultValue);
    }

    public void set(String key, String value) {
        configRepo.save(SystemConfig.builder()
                .key(key)
                .value(value)
                .build());
    }
}

