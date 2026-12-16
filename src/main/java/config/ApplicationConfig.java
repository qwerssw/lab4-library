package config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApplicationConfig {
    private static final Logger logger =
            LoggerFactory.getLogger(ApplicationConfig.class);

    private final String environment;
    private final int maxBooksPerReader;
    private final int loanDurationDays;

    private ApplicationConfig(String environment,
                              int maxBooksPerReader,
                              int loanDurationDays) {
        this.environment = environment;
        this.maxBooksPerReader = maxBooksPerReader;
        this.loanDurationDays = loanDurationDays;
    }

    public static ApplicationConfig load(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Путь к конфигу не указан");
        }
        logger.info("Загрузка конфигурации из {}", path);
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(path)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Не удалось загрузить конфигурацию: " + path, e);
        }
        return fromProperties(props);
    }

    public static ApplicationConfig fromProperties(Properties props) {
        String env = requireString(props, "app.environment");
        if (!"dev".equals(env) && !"test".equals(env)) {
            throw new IllegalStateException(
                    "Неподдерживаемое окружение: " + env);
        }
        int maxBooks = requirePositiveInt(
                props, "library.max.books.per.reader");
        int loanDays = requirePositiveInt(
                props, "library.loan.duration.days");
        if (loanDays > 365) {
            throw new IllegalStateException(
                    "Срок выдачи вне диапазона (1-365): " + loanDays);
        }
        logger.info("Конфигурация загружена: env={}, maxBooks={}, loanDays={}",
                env, maxBooks, loanDays);
        return new ApplicationConfig(env, maxBooks, loanDays);
    }

    public static ApplicationConfig of(String environment,
                                       int maxBooks,
                                       int loanDays) {
        return new ApplicationConfig(environment, maxBooks, loanDays);
    }

    private static String requireString(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Отсутствует обязательный параметр: " + key);
        }
        return value.trim();
    }

    private static int requirePositiveInt(Properties props, String key) {
        String value = requireString(props, key);
        int parsed;
        try {
            parsed = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Параметр " + key + " должен быть числом: " + value);
        }
        if (parsed <= 0) {
            throw new IllegalStateException(
                    "Параметр " + key + " должен быть > 0: " + parsed);
        }
        return parsed;
    }

    public String getEnvironment() { return environment; }
    public int getMaxBooksPerReader() { return maxBooksPerReader; }
    public int getLoanDurationDays() { return loanDurationDays; }
}