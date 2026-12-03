package Exceptions;

public class ExchangeRateAlreadyExists extends RuntimeException {
    public ExchangeRateAlreadyExists(String message) {
        super(message);
    }
}
