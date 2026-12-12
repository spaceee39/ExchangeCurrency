package com.spaceee39.exchange.DTO;

public record CurrencyRequestDto(
    String fullName,
    String code,
    String sign
) { }
