package com.spaceee39.exchange.Config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.util.Properties;

import static com.spaceee39.exchange.Config.ConfigLoader.loadConfig;

public final class HikariDataSourceFabric {

    private HikariDataSourceFabric(){}

    //статик который возвращает наше хранилище данных (Connection), наш так называемый Пул
    public static HikariDataSource create(){
        Properties dbConfig = loadConfig();
        // создаем конфиг нашего пула соединений
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(dbConfig.getProperty("jdbc.url"));
        hikariConfig.setUsername(dbConfig.getProperty("jdbc.username"));
        hikariConfig.setPassword(dbConfig.getProperty("jdbc.password"));
        hikariConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return new HikariDataSource(hikariConfig);
    }
}
