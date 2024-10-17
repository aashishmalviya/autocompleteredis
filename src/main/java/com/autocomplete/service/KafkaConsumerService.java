package com.autocomplete.service;

import com.autocomplete.config.KafkaConfig;
import com.autocomplete.model.SearchTerm;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class KafkaConsumerService implements Runnable {
    
    private final KafkaConsumer<String, String> consumer;
    private final IndexBuilderService indexBuilder;
    private final ObjectMapper objectMapper;
    private volatile boolean running = true;
    
    public KafkaConsumerService(IndexBuilderService indexBuilder) {
        this.indexBuilder = indexBuilder;
        this.objectMapper = new ObjectMapper();
        
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaConfig.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaConfig.getConsumerGroupId());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        props.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, "1000");
        
        this.consumer = new KafkaConsumer<>(props);
        this.consumer.subscribe(Collections.singletonList(KafkaConfig.getTopicName()));
    }
    
    @Override
    public void run() {
        System.out.println("Kafka Consumer started...");
        
        try {
            while (running) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                
                for (ConsumerRecord<String, String> record : records) {
                    try {
                        SearchTerm searchTerm = objectMapper.readValue(record.value(), SearchTerm.class);
                        indexBuilder.indexSearchTerm(searchTerm);
                    } catch (Exception e) {
                        System.err.println("Error processing record: " + e.getMessage());
                    }
                }
            }
        } finally {
            consumer.close();
        }
    }
    
    public void shutdown() {
        running = false;
    }
}
