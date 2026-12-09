package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties PROPERTIES = loadProperties();
    private static final ObjectMapper JSON = new ObjectMapper();

    private ConfigReader() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing config.properties on the test classpath.");
            }
            properties.load(input);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Could not load config.properties.", e);
        }
    }

    public static String getProperty(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration property: " + key);
        }
        return value.trim();
    }

    public static int getInt(String key) {
        try {
            return Integer.parseInt(getProperty(key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Configuration property '" + key + "' must be an integer.", e);
        }
    }

    public static boolean getBoolean(String key) {
        String value = getProperty(key);
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new IllegalArgumentException("Configuration property '" + key + "' must be true or false.");
        }
        return Boolean.parseBoolean(value);
    }

    public static JsonNode readJson(String resourceName) {
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IllegalStateException("Missing JSON resource on the test classpath: " + resourceName);
            }
            return JSON.readTree(input);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read JSON resource: " + resourceName, e);
        }
    }

    public static String getJsonString(JsonNode json, String key) {
        JsonNode value = json.get(key);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException("Missing or invalid JSON string value: " + key);
        }
        return value.asText();
    }

    public static List<String> getJsonStringList(JsonNode json, String key) {
        JsonNode values = json.get(key);
        if (values == null || !values.isArray() || values.isEmpty()) {
            throw new IllegalArgumentException("Missing or invalid JSON string array: " + key);
        }
        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            if (!value.isTextual() || value.asText().isBlank()) {
                throw new IllegalArgumentException("JSON array '" + key + "' must contain non-empty strings.");
            }
            result.add(value.asText());
        }
        return List.copyOf(result);
    }
}
