package com.autocomplete.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RedisConfig {
    
    private static final Properties properties = new Properties();
    
    static {
        try (InputStream input = RedisConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Failed to load application.properties");
        }
    }
    
    public static String getHost() {
        return properties.getProperty("redis.host", "localhost");
    }
    
    public static int getPort() {
        return Integer.parseInt(properties.getProperty("redis.port", "6379"));
    }
    
    public static int getTimeout() {
        return Integer.parseInt(properties.getProperty("redis.timeout", "2000"));
    }
}
