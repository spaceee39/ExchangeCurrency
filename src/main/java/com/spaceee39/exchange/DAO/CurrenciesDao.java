package com.spaceee39.exchange.DAO;

import com.spaceee39.exchange.Exceptions.CurrencyAlreadyExistsException;
import com.spaceee39.exchange.Exceptions.CurrencySaveException;
import com.spaceee39.exchange.Exceptions.DatabaseException;
import com.spaceee39.exchange.Model.Currency;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CurrenciesDao {

    private final DataSource connectionSource;

    private static final String GET_ALL_CURRENCIES = "SELECT * FROM currencies";
    private static final String GET_BY_CODE = "SELECT * FROM currencies WHERE code = ?";
    private static final String ADD_NEW_CURRENCY = "INSERT INTO currencies (code, FullName, Sign) value (?, ?, ?)";

    public List<Currency> findAll(){
        List<Currency> currencyList = new ArrayList<>();
        try(Connection connection = connectionSource.getConnection();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(GET_ALL_CURRENCIES);) {
            while (resultSet.next()){
                currencyList.add(mapToCurrency(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("An error occurred while searching for currencies.");
        }
        return currencyList;
    }

    public Optional<Currency> findCurrencyByCode(String currencyCode) {
        try (Connection connection = connectionSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_BY_CODE)) {
            statement.setString(1, currencyCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapToCurrency(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return Optional.empty(); // валюта не найдена
    }

    public Currency save(Currency currency){
        if (currency.getCode() == null || currency .getName() == null || currency.getSign() == null) {
            throw new IllegalArgumentException("Currency fields must not be null");
        }
        try(Connection connection = connectionSource.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(ADD_NEW_CURRENCY, Statement.RETURN_GENERATED_KEYS);) {
            preparedStatement.setString(1,currency.getCode());
            preparedStatement.setString(2, currency.getName());
            preparedStatement.setString(3, currency.getSign());
            preparedStatement.executeUpdate();
            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (!resultSet.next()){
                throw new DatabaseException("Failed to retrieve the ID of the added currency");
            }
            return new Currency(resultSet.getLong(1),
                                currency.getCode(),
                                currency.getName(),
                                currency.getSign());
            } catch (SQLException e) {
            if(e.getErrorCode() == 1062){
                throw new CurrencyAlreadyExistsException("This currency already exists", e);
            }
            throw new CurrencySaveException("Currency not saved" + currency.getCode(), e);
        }
    }

    private Currency mapToCurrency(ResultSet resultSet){
        try {
            Long id = (long) resultSet.getInt("ID");
            String code = resultSet.getString("code");
            String fullName = resultSet.getString("FullName");
            String sign = resultSet.getString("Sign");
            return new Currency(id, code, fullName, sign);
        } catch (SQLException e) {
            throw new DatabaseException(e.getMessage());
        }
    }

    public CurrenciesDao(DataSource connectionSource) {
        this.connectionSource = connectionSource;
    }
}
