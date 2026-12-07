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

    public int getPort() {
        String key = "server.port";
        String value = requireValue(properties, key);

        final int port;
        try {
            port = Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid port value for key: " + key,
                    exception
            );
        }

        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException(
                    "Invalid port value for key: " + key
            );
        }

        return port;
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