package com.spaceee39.exchange.Exceptions;

public class CurrencyAlreadyExistsException extends RuntimeException {
    public CurrencyAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
