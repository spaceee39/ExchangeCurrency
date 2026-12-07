package Service;

import DAO.CurrenciesDao;
import DAO.ExchangeRatesDao;
import DTO.ExchangeRateRequestDto;
import DTO.ExchangeRateResponseDto;
import Exceptions.CurrencyAlreadyExists;
import Exceptions.CurrencyNotFoundException;
import Exceptions.ExchangeRateAlreadyExists;
import Exceptions.ExchangeRateNotFoundException;
import Model.Currency;
import Model.ExchangeRate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRatesService {
    private final ExchangeRatesDao exchangeRatesDao;
    private final CurrenciesDao currenciesDao;

    public List<ExchangeRateResponseDto> getAllExchangeRates(){
        List<ExchangeRate> exchangeRateList = exchangeRatesDao.findAll();
        if(!exchangeRateList.isEmpty()){
            List<ExchangeRateResponseDto> responseDtos = new ArrayList<>();
            for(ExchangeRate exchangeRate : exchangeRateList){
                responseDtos.add(new ExchangeRateResponseDto(exchangeRate.getId(), exchangeRate.getBaseCurrencyId(), exchangeRate.getTargetCurrencyId(), exchangeRate.getRate()));
            }
            return responseDtos;
        } else throw new ExchangeRateNotFoundException("ExchangeRates not found");
    }

    public ExchangeRateResponseDto getRateByCodes(String baseCurrencyCode, String targetCurrencyCode) {
        Optional<ExchangeRate> exchangeRate = exchangeRatesDao.findByCodes(baseCurrencyCode, targetCurrencyCode);
        if(exchangeRate.isEmpty()) throw new ExchangeRateNotFoundException("Exchange rate not found.");
        return new ExchangeRateResponseDto(exchangeRate.get().getId(), exchangeRate.get().getBaseCurrencyId(), exchangeRate.get().getTargetCurrencyId(), exchangeRate.get().getRate());
    }

    public ExchangeRateResponseDto createNewRate(ExchangeRateRequestDto exchangeRateRequestDto){
        Optional<Currency> baseCurrency = currenciesDao.findCurrencyByCode(exchangeRateRequestDto.BaseCurrencyCode());
        Optional<Currency> targetCurrency = currenciesDao.findCurrencyByCode(exchangeRateRequestDto.TargetCurrencyCode());
        if(baseCurrency.isEmpty() || targetCurrency.isEmpty()){
            throw new CurrencyNotFoundException("One (or both) currencies of a currency pair does not exist");
        }
        Optional<ExchangeRate> rate = exchangeRatesDao.findByCodes(baseCurrency.get().getCode(),targetCurrency.get().getCode());
        exchangeRatesDao.save(baseCurrency.get(), targetCurrency.get(), exchangeRateRequestDto.rate());
        Optional<ExchangeRate> exchangeRate = exchangeRatesDao.findByCodes(baseCurrency.get().getCode(), targetCurrency.get().getCode());
        return new ExchangeRateResponseDto(exchangeRate.get().getId(), exchangeRate.get().getBaseCurrencyId(), exchangeRate.get().getTargetCurrencyId(), exchangeRate.get().getRate());
    }

    public ExchangeRateResponseDto patchRate(ExchangeRateRequestDto exchangeRateRequestDto){
        Optional<ExchangeRate> exchangeRateOptional = exchangeRatesDao.findByCodes(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode());
        if(exchangeRateOptional.isPresent()){
            exchangeRatesDao.updateRate(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode(), exchangeRateRequestDto.rate());
        } else throw new ExchangeRateNotFoundException("Exchange rate not found.");
        Optional<ExchangeRate> updatedRateOpt = exchangeRatesDao.findByCodes(exchangeRateRequestDto.BaseCurrencyCode(), exchangeRateRequestDto.TargetCurrencyCode());
        return new ExchangeRateResponseDto(updatedRateOpt.get().getId(), updatedRateOpt.get().getBaseCurrencyId(), updatedRateOpt.get().getTargetCurrencyId(), updatedRateOpt.get().getRate());
    }

    public ExchangeRatesService(ExchangeRatesDao exchangeRatesDao, CurrenciesDao currenciesDao) {
        this.exchangeRatesDao = exchangeRatesDao;
        this.currenciesDao = currenciesDao;
    }
}
