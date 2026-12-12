package com.spaceee39.exchange.Service;

import com.spaceee39.exchange.DAO.CurrenciesDao;
import com.spaceee39.exchange.DAO.ExchangeRatesDao;
import com.spaceee39.exchange.DTO.ExchangeRateRequestDto;
import com.spaceee39.exchange.DTO.ExchangeRateResponseDto;
import com.spaceee39.exchange.Exceptions.CurrencyNotFoundException;
import com.spaceee39.exchange.Exceptions.ExchangeRateNotFoundException;
import com.spaceee39.exchange.Model.Currency;
import com.spaceee39.exchange.Model.ExchangeRate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.spaceee39.exchange.Mapper.DtoMapper.rateToDto;

public class ExchangeRatesService {
    private final ExchangeRatesDao exchangeRatesDao;
    private final CurrenciesDao currenciesDao;



    public List<ExchangeRateResponseDto> getAllExchangeRates(){
        List<ExchangeRate> exchangeRateList = exchangeRatesDao.findAll();
        if(!exchangeRateList.isEmpty()){
            List<ExchangeRateResponseDto> responseDtos = new ArrayList<>();
            for(ExchangeRate exchangeRate : exchangeRateList){
                responseDtos.add(rateToDto(exchangeRate));
            }
            return responseDtos;
        } else throw new ExchangeRateNotFoundException("ExchangeRates not found");
    }

    public ExchangeRateResponseDto getRateByCodes(String baseCurrencyCode, String targetCurrencyCode) {
        Optional<ExchangeRate> exchangeRate = exchangeRatesDao.findByCodes(baseCurrencyCode, targetCurrencyCode);
        if(exchangeRate.isEmpty()) throw new ExchangeRateNotFoundException("Exchange rate not found.");
        return rateToDto(exchangeRate.get());
    }

    public ExchangeRateResponseDto createNewRate(ExchangeRateRequestDto exchangeRateRequestDto){
        Optional<Currency> baseCurrency = currenciesDao.findCurrencyByCode(exchangeRateRequestDto.BaseCurrencyCode());
        Optional<Currency> targetCurrency = currenciesDao.findCurrencyByCode(exchangeRateRequestDto.TargetCurrencyCode());
        if(baseCurrency.isEmpty() || targetCurrency.isEmpty()){
            throw new CurrencyNotFoundException("One (or both) currencies of a currency pair does not exist");
        }
        exchangeRatesDao.save(baseCurrency.get(), targetCurrency.get(), exchangeRateRequestDto.rate());
        Optional<ExchangeRate> exchangeRate = exchangeRatesDao.findByCodes(baseCurrency.get().getCode(), targetCurrency.get().getCode());
        return rateToDto(exchangeRate.get());
    }

    public ExchangeRateResponseDto patchRate(ExchangeRateRequestDto exchangeRateRequestDto){
        Optional<ExchangeRate> exchangeRateOptional = exchangeRatesDao.findByCodes(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode());
        if(exchangeRateOptional.isPresent()){
            exchangeRatesDao.updateRate(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode(), exchangeRateRequestDto.rate());
        } else throw new ExchangeRateNotFoundException("Exchange rate not found.");
        Optional<ExchangeRate> updatedRateOpt = exchangeRatesDao.findByCodes(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode());
        return rateToDto(updatedRateOpt.get());
    }

    public ExchangeRatesService(ExchangeRatesDao exchangeRatesDao, CurrenciesDao currenciesDao) {
        this.exchangeRatesDao = exchangeRatesDao;
        this.currenciesDao = currenciesDao;
    }
}
