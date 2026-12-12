package com.spaceee39.exchange.Mapper;

import com.spaceee39.exchange.DTO.CurrencyRequestDto;
import com.spaceee39.exchange.DTO.CurrencyResponseDto;
import com.spaceee39.exchange.DTO.ExchangeRateResponseDto;
import com.spaceee39.exchange.Model.Currency;
import com.spaceee39.exchange.Model.ExchangeRate;

public class DtoMapper {

    public static CurrencyResponseDto currencyToDto (Currency currency){
        return new CurrencyResponseDto(currency.getId(), currency.getName(), currency.getCode(), currency.getSign());
    }

    public static ExchangeRateResponseDto rateToDto(ExchangeRate exchangeRate){
        return new ExchangeRateResponseDto(exchangeRate.getId(), currencyToDto(exchangeRate.getBaseCurrency()), currencyToDto(exchangeRate.getTargetCurrency()), exchangeRate.getRate());
    }

    public static Currency dtoToCurrency(CurrencyRequestDto currencyRequestDto ){
        return new Currency(currencyRequestDto.code(), currencyRequestDto.fullName(), currencyRequestDto.sign());
    }

}
