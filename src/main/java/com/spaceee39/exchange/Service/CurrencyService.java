package com.spaceee39.exchange.Service;

import com.spaceee39.exchange.DAO.CurrenciesDao;
import com.spaceee39.exchange.DTO.CurrencyRequestDto;
import com.spaceee39.exchange.DTO.CurrencyResponseDto;
import com.spaceee39.exchange.Exceptions.CurrencyNotFoundException;
import com.spaceee39.exchange.Model.Currency;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.spaceee39.exchange.Mapper.DtoMapper.dtoToCurrency;


public class CurrencyService {

    private final CurrenciesDao currenciesDao;

    public List<CurrencyResponseDto> getCurrencyList(){
        List<Currency> currencyList = currenciesDao.findAll();
        List<CurrencyResponseDto> currencyDtoList = new ArrayList<>();
        for(Currency currency : currencyList){
            currencyDtoList.add(new CurrencyResponseDto(currency.getId(),currency.getName(), currency.getCode(), currency.getSign()));
        }
        return currencyDtoList;
    }

    public CurrencyResponseDto getCurrencyByCode(String code) {
        Currency currency = currenciesDao.findCurrencyByCode(code).orElseThrow(() -> new CurrencyNotFoundException("Currency not found: " + code));
        return new CurrencyResponseDto(currency.getId(), currency.getName(), currency.getCode(), currency.getSign());
    }

    public CurrencyResponseDto addNewCurrency(CurrencyRequestDto currencyRequestDto){
        Currency currency = dtoToCurrency(currencyRequestDto);
        currenciesDao.save(currency);
        Optional<Currency> cur = currenciesDao.findCurrencyByCode(currency.getCode());
        if(cur.isPresent()) {
            return new CurrencyResponseDto(cur.get().getId(), cur.get().getName(), cur.get().getCode(), cur.get().getSign());
        } else throw new CurrencyNotFoundException("Currency not found");
    }

    public CurrencyService(CurrenciesDao currenciesDao){
        this.currenciesDao = currenciesDao;
    }
}
