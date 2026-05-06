package com.exchange.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FrankfurterResponse {
    private String base;
    private String quote;
    private LocalDate date;
    private BigDecimal rate;
}
