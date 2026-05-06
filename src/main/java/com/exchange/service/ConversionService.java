package com.exchange.service;

import com.exchange.dto.request.ConversionRequest;
import com.exchange.dto.response.ConversionResponse;
import com.exchange.entity.ConversionRecord;
import com.exchange.repository.ConversionRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConversionService {
    private final ConversionRecordRepository repository;
    private final ExchangeRateService exchangeRateService;

    @Transactional
    public ConversionResponse convert(ConversionRequest request) {
        BigDecimal rate = exchangeRateService.getExchangeRateWithCache(
            request.getFrom().toUpperCase(),
            request.getTo().toUpperCase()
        );

        BigDecimal convertedAmount = request.getAmount().multiply(rate);

        ConversionRecord record = new ConversionRecord();
        record.setFromCurrency(request.getFrom().toUpperCase());
        record.setToCurrency(request.getTo().toUpperCase());
        record.setOriginalAmount(request.getAmount());
        record.setConvertedAmount(convertedAmount);
        record.setRate(rate);
        record.setTimestamp(LocalDateTime.now());

        repository.save(record);

        return ConversionResponse.builder()
            .from(request.getFrom())
            .to(request.getTo())
            .originalAmount(request.getAmount())
            .convertedAmount(convertedAmount)
            .rate(rate)
            .timestamp(LocalDateTime.now())
            .build();
    }
}
