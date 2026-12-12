package com.spaceee39.exchange.DTO;

import java.math.BigDecimal;

public record ExchangeRateRequestDto(
        String BaseCurrencyCode,
        String TargetCurrencyCode,
        BigDecimal rate
) {
}
