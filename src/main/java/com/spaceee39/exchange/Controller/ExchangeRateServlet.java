package com.spaceee39.exchange.Controller;

import com.spaceee39.exchange.DTO.ExchangeRateRequestDto;
import com.spaceee39.exchange.DTO.ExchangeRateResponseDto;
import com.spaceee39.exchange.Exceptions.ExchangeRateNotFoundException;
import com.spaceee39.exchange.Exceptions.PathNotFoundException;
import com.spaceee39.exchange.Exceptions.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends BaseServlet{

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try{
            String path = getPathInfo(req);
            if(path == null || !path.matches("[A-Z]{6}")){
                sendError(resp, 400, "Incorrect currency code");
                return;
            }
            String baseCurrencyCode = path.substring(0,3);
            String targetCurrencyCode = path.substring(3);
            compareCodes(baseCurrencyCode, targetCurrencyCode);
            ExchangeRateResponseDto exchangeRateResponseDto = exchangeRatesService.getRateByCodes(baseCurrencyCode, targetCurrencyCode);
            setHttpResponse(resp, 200, objectMapper.writeValueAsString(exchangeRateResponseDto));
        } catch (ValidationException | PathNotFoundException e) {
            sendError(resp, 400, e.getMessage());
        } catch (ExchangeRateNotFoundException e){
            sendError(resp, 404, "Exchange rate not found for the pair");
        } catch (RuntimeException e){
            sendError(resp, 500, "An unexpected error occurred");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String path = getPathInfo(req);
            if(path == null || !path.matches("[A-Z]{6}")){
                sendError(resp, 400, "Incorrect currency code");
                return;
            }
            String baseCurrencyCode = path.substring(0, 3);
            String targetCurrencyCode = path.substring(3, 6);
            compareCodes(baseCurrencyCode, targetCurrencyCode);
            BigDecimal rate = getBigDecimal(req, "rate");
            ExchangeRateResponseDto exchangeRateResponseDto = exchangeRatesService.patchRate(new ExchangeRateRequestDto(baseCurrencyCode, targetCurrencyCode, rate));
            setHttpResponse(resp, 200, objectMapper.writeValueAsString(exchangeRateResponseDto));
        } catch (ValidationException e) {
            sendError(resp, 400, e.getMessage());
        } catch(NullPointerException e){
            sendError(resp, 400, "Currency codes are missing from the address.");
        } catch (ExchangeRateNotFoundException e){
            sendError(resp, 404, e.getMessage());
        } catch(RuntimeException e){
            sendError(resp, 500, "Internal server error");
        }
    }
}
