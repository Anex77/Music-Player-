package com.musicplayer.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class EnvironmentConfig {

    private static volatile Map<String, String> dotEnvValues;

    private EnvironmentConfig() {
    }

    public static String get(String name) throws SQLException {
        String value = System.getenv(name);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return loadDotEnv().get(name);
    }

    private static Map<String, String> loadDotEnv() throws SQLException {
        Map<String, String> values = dotEnvValues;
        if (values != null) {
            return values;
        }
        synchronized (EnvironmentConfig.class) {
            values = dotEnvValues;
            if (values == null) {
                dotEnvValues = values = readDotEnv();
            }
        }
        return values;
    }

    private static Map<String, String> readDotEnv() throws SQLException {
        Path file = Path.of(".env");
        if (!Files.exists(file)) {
            return Map.of();
        }
        if (!Files.isRegularFile(file)) {
            throw new SQLException("The .env configuration path is not a file.");
        }

        Map<String, String> values = new HashMap<>();
        try {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.strip();
                if (trimmed.startsWith("\uFEFF")) {
                    trimmed = trimmed.substring(1).stripLeading();
                }
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator < 0) {
                    continue;
                }
                String key = trimmed.substring(0, separator).trim();
                if (key.startsWith("export ")) {
                    key = key.substring("export ".length()).trim();
                }
                String value = trimmed.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException exception) {
            throw new SQLException("Could not read the .env configuration file.", exception);
        }
        return Map.copyOf(values);
    }
}
