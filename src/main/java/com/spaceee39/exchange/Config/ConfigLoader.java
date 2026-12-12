package com.spaceee39.exchange.Config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigLoader {

    private ConfigLoader(){}

    public static Properties loadConfig(){
        Properties properties = new Properties();
        try (
            InputStream inputStream = ConfigLoader.class.getClassLoader().getResourceAsStream("application.properties");
            ){
            if (inputStream == null) {
                throw new IllegalStateException("Файл application.properties не найден в classpath");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return properties;
    }
}
