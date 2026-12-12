package com.spaceee39.exchange.Controller;

import com.spaceee39.exchange.DTO.CurrencyResponseDto;
import com.spaceee39.exchange.Exceptions.CurrencyNotFoundException;
import com.spaceee39.exchange.Exceptions.PathNotFoundException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/currency/*")
public class CurrencyServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String currencyCode = getPathInfo(req);
            if(!currencyCode.matches("[A-Z]{3}")){
                sendError(resp, 400, "Invalid currency code.");
                return;
            }
            CurrencyResponseDto currencyResponseDto = currencyService.getCurrencyByCode(currencyCode);
            setHttpResponse(resp, 200, objectMapper.writeValueAsString(currencyResponseDto));
        } catch (PathNotFoundException e){
            sendError(resp, 400, e.getMessage());
        } catch (CurrencyNotFoundException e) {
            sendError(resp, 404, "Currency is not found.");
        } catch (RuntimeException e){
            sendError(resp, 500, "An unexpected error occurred.");
        }
    }
}
