package ua.library.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

public final class AppConfig {
    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    public static AppConfig load() throws IOException {
        Properties properties = new Properties();

        try (InputStream input =
                     AppConfig.class.getResourceAsStream("/app.properties")) {
            if (input == null) {
                throw new IOException("Resource app.properties was not found");
            }
            properties.load(input);
        }

        return new AppConfig(properties);
    }

    public Path getPath(String key) {
        return Path.of(requireValue(properties, key));
    }

    public static String requireValue(Properties properties, String key) {
        Objects.requireNonNull(properties, "Properties must not be null");

        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration key: " + key
            );
        }

        return value.trim();
    }
}