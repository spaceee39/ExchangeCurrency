package Listener;

import Config.DataHikariSourceFabric;
import Controller.ExchangeServlet;
import DAO.CurrenciesDao;
import DAO.ExchangeRatesDao;
import Service.CurrencyService;
import Service.ExchangeRatesService;
import Service.ExchangeService;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

@WebListener
public class ApplicationContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        HikariDataSource connectionSource = null;
        try {
            connectionSource = DataHikariSourceFabric.create();
            // создаем все, что будем держать в контексте приложения
            CurrenciesDao currenciesDao = new CurrenciesDao(connectionSource);
            ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao(connectionSource);
            ObjectMapper objectMapper = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();
            CurrencyService currencyService = new CurrencyService(currenciesDao);
            ExchangeRatesService exchangeRatesService = new ExchangeRatesService(exchangeRatesDao, currenciesDao);
            ExchangeService exchangeService = new ExchangeService(exchangeRatesDao);
            ServletContext servletContext = sce.getServletContext();
            servletContext.setAttribute("currenciesDao", currenciesDao);
            servletContext.setAttribute("exchangeRatesDao", exchangeRatesDao);
            servletContext.setAttribute("objectMapper", objectMapper);
            servletContext.setAttribute("currencyService", currencyService);
            servletContext.setAttribute("exchangeRatesService", exchangeRatesService);
            servletContext.setAttribute("exchangeService", exchangeService);
            // кладем пулл в контекст чтобы потом корректно завершить программу
            servletContext.setAttribute("connectionSource", connectionSource);
        }catch (Exception e){
            e.printStackTrace();
            if (connectionSource != null) connectionSource.close();
            throw new IllegalStateException("Failed to initialize context");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContext servletContext = sce.getServletContext();
        HikariDataSource connectionSource = (HikariDataSource) servletContext.getAttribute("connectionSource");
        if(connectionSource != null) connectionSource.close();
    }
}
