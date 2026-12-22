
package com.api.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    // Load configuration when the class is initialized
    static {

        try (InputStream input = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "config.properties file not found!");
            }

            properties.load(input);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to load configuration file", e);
        }
    }

    // Retrieve any property using its key
    public static String getProperty(String key) {

        String value = properties.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Configuration property missing: " + key);
        }

        return value.trim();
    }

    // Retrieve base URL
    public static String getBaseUrl() {

        return getProperty("baseUrl");
    }
}
