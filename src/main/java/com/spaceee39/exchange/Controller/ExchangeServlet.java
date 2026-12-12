package com.spaceee39.exchange.Controller;

import com.spaceee39.exchange.DTO.ExchangeRequestDto;
import com.spaceee39.exchange.DTO.ExchangeResponseDto;
import com.spaceee39.exchange.Exceptions.ExchangeRateNotFoundException;
import com.spaceee39.exchange.Exceptions.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends BaseServlet{

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String baseCurrencyCode = getCurrencyCode(req, "from");
            String targetCurrencyCode = getCurrencyCode(req, "to");
            super.compareCodes(baseCurrencyCode, targetCurrencyCode);
            BigDecimal amount = getBigDecimal(req, "amount");
            ExchangeResponseDto exchange = exchangeService.makeExchange(new ExchangeRequestDto(baseCurrencyCode, targetCurrencyCode, amount));
            setHttpResponse(resp, 200, objectMapper.writeValueAsString(exchange));
        } catch (ValidationException e) {
            sendError(resp, 400, e.getMessage());
        } catch (ExchangeRateNotFoundException e){
            sendError(resp, 404, e.getMessage());
        } catch (RuntimeException e) {
            sendError(resp, 500, "Internal server error");
        }
    }

}
