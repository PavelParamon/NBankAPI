package api.configs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Config INSTANCE = new Config();
    private final Properties properties = new Properties();

    private Config() {
        String env = System.getProperty("env", "local");
        try (InputStream inputStream = getClass().getClassLoader()
                                                 .getResourceAsStream("config-%s.properties".formatted(env))) {
            if (inputStream == null) {
                throw new RuntimeException("config-%s.properties not found in resources".formatted(env));
            }
            properties.load(inputStream);
        } catch (IOException ex) {
            throw new RuntimeException("Fail to load config-%s.properties".formatted(env) + "\n" + ex.getMessage());
        }
    }

    public static String getProperty(String key) {
        // ПРИОРИТЕТ 1 - это системное свойство baseApiUrl =..
        String systemValue = System.getProperty(key);

        if (systemValue != null) {
            return systemValue;
        }

        // ПРИОРИТЕТ 2 - это переменная окружения baseApiUrl - BASEAPIURL
        // admin.username -> ADMIN_USERNAME
        String envKey = key.toUpperCase().replace('.', '_');

        String envValue = System.getenv(envKey);
        if (envValue != null) {
            return envValue;
        }

        // ПРИОРИТЕТ 3 - это config.properties
        return INSTANCE.properties.getProperty(key);
    }
}
