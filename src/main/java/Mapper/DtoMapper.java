package Mapper;

import DTO.CurrencyResponseDto;
import DTO.ExchangeRateResponseDto;
import DTO.ExchangeResponseDto;
import Model.Currency;
import Model.ExchangeRate;

public class DtoMapper {

    public static CurrencyResponseDto currencyToDto (Currency currency){
        return new CurrencyResponseDto(currency.getId(), currency.getName(), currency.getCode(), currency.getSign());
    }

    public static ExchangeRateResponseDto rateToDto(ExchangeRate exchangeRate){
        return new ExchangeRateResponseDto(exchangeRate.getId(), currencyToDto(exchangeRate.getBaseCurrencyId()), currencyToDto(exchangeRate.getTargetCurrencyId()), exchangeRate.getRate());
    }

}
