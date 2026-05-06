package com.exchange.service;

import com.exchange.client.FrankfurterClient;
import com.exchange.dto.response.FrankfurterResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {
    private final FrankfurterClient frankfurterClient;

    @Cacheable(value = "exchangeRates", key = "#from + ':' + #to", unless = "#result == null or #result == 0")
    public BigDecimal getExchangeRateWithCache(String from, String to) {
        log.info("Calling external api...");
        if (from.equalsIgnoreCase(to)) {
            return BigDecimal.ONE;
        }

        FrankfurterResponse resp = frankfurterClient.getExchangeRate(from, to);

        return resp.getRate();
    }
}
