package com.spaceee39.exchange.Service;

import com.spaceee39.exchange.DAO.ExchangeRatesDao;
import com.spaceee39.exchange.DTO.ExchangeRequestDto;
import com.spaceee39.exchange.DTO.ExchangeResponseDto;
import com.spaceee39.exchange.Exceptions.ExchangeRateNotFoundException;
import com.spaceee39.exchange.Model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import static com.spaceee39.exchange.Mapper.DtoMapper.currencyToDto;

public class ExchangeService {

    ExchangeRatesDao exchangeRatesDao;

    public ExchangeResponseDto makeExchange(ExchangeRequestDto exchangeRequestDto){
        Optional<ExchangeRate> directRate = exchangeRatesDao.findByCodes(exchangeRequestDto.baseCurrencyCode(), exchangeRequestDto.targetCurrencyCode());
        if(directRate.isPresent()){
            return new ExchangeResponseDto(currencyToDto(directRate.get().getBaseCurrency()), currencyToDto(directRate.get().getTargetCurrency()), directRate.get().getRate(), exchangeRequestDto.amount(), getConvertedAmount(directRate.get(), exchangeRequestDto.amount()));
        }
        Optional<ExchangeRate> reverseRate = exchangeRatesDao.findByCodes(exchangeRequestDto.targetCurrencyCode(), exchangeRequestDto.baseCurrencyCode());
        if(reverseRate.isPresent()){
            return new ExchangeResponseDto(currencyToDto(reverseRate.get().getBaseCurrency()), currencyToDto(reverseRate.get().getTargetCurrency()), reverseRate.get().getRate(), exchangeRequestDto.amount(), getConvertedAmount(reverseRate.get(), exchangeRequestDto.amount()));
        }
        Optional<ExchangeRate> exToUsd = exchangeRatesDao.findByCodes(exchangeRequestDto.baseCurrencyCode(), "USD");
        Optional<ExchangeRate> exFromUsd = exchangeRatesDao.findByCodes( "USD", exchangeRequestDto.targetCurrencyCode());
        if(exToUsd.isEmpty() || exFromUsd.isEmpty()) throw new ExchangeRateNotFoundException("ExchangeRate not found");
        BigDecimal rateThroughUsd = exToUsd.get().getRate().multiply(exFromUsd.get().getRate());
        ExchangeRate ex = new ExchangeRate(exToUsd.get().getBaseCurrency(), exFromUsd.get().getTargetCurrency(), rateThroughUsd);
        return new ExchangeResponseDto(currencyToDto(ex.getBaseCurrency()), currencyToDto(ex.getTargetCurrency()),ex.getRate(), exchangeRequestDto.amount(), getConvertedAmount(ex, exchangeRequestDto.amount()));
    }

    public ExchangeService(ExchangeRatesDao exchangeRatesDao) {
        this.exchangeRatesDao = exchangeRatesDao;
    }

    private Optional<ExchangeRate> findRateForExchange(String baseCode, String targetCode, List<ExchangeRate> rates){
        for (ExchangeRate exRate : rates){
            //прямой обмен
            if(exRate.getBaseCurrency().getCode().equals(baseCode)&&
               exRate.getTargetCurrency().getCode().equals(targetCode)){
                return Optional.of(exRate);
            }
            //через обратный курс
            if (exRate.getBaseCurrency().getCode().equals(targetCode) &&
                    exRate.getTargetCurrency().getCode().equals(baseCode)) {
                BigDecimal inverseRate = BigDecimal.ONE.divide(exRate.getRate(), 6, RoundingMode.HALF_UP);
                return Optional.of(new ExchangeRate(exRate.getTargetCurrency(), exRate.getBaseCurrency(), inverseRate));
            }
        }
        return Optional.empty();
    }

    private BigDecimal getConvertedAmount(ExchangeRate exchangeRate, BigDecimal amount){
        return amount.multiply(exchangeRate.getRate()).setScale(2, RoundingMode.HALF_UP);
    }
}
