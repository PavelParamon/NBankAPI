package api.configs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private static final Config INSTANCE = new Config();
    private final Properties properties = new Properties();

    private Config() {
        String env = System.getProperty("env", "local");
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config-%s.properties".formatted(env))) {
            if (inputStream == null)
                throw new RuntimeException("config-%s.properties not found in resources".formatted(env));
            properties.load(inputStream);
        } catch (IOException ex) {
            throw new RuntimeException("Fail to load config-%s.properties".formatted(env) + "\n" + ex.getMessage());
        }
    }

    public static String getProperty(String keyProperty) {
        return INSTANCE.properties.getProperty(keyProperty);
    }
}
