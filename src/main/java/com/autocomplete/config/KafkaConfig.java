package com.autocomplete.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class KafkaConfig {
    
    private static final Properties properties = new Properties();
    
    static {
        try (InputStream input = KafkaConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            System.err.println("Failed to load application.properties");
        }
    }
    
    public static String getBootstrapServers() {
        return properties.getProperty("kafka.bootstrap.servers", "localhost:9092");
    }
    
    public static String getTopicName() {
        return properties.getProperty("kafka.topic.search-terms", "search-term-updates");
    }
    
    public static String getConsumerGroupId() {
        return properties.getProperty("kafka.consumer.group.id", "autocomplete-consumer-group");
    }
}
