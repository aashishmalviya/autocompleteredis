package com.autocomplete.producer;

import com.autocomplete.config.KafkaConfig;
import com.autocomplete.model.SearchTerm;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class SearchTermProducer {
    
    private final KafkaProducer<String, String> producer;
    private final ObjectMapper objectMapper;
    
    public SearchTermProducer() {
        this.objectMapper = new ObjectMapper();
        
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaConfig.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "1");
        props.put(ProducerConfig.RETRIES_CONFIG, 3);
        props.put(ProducerConfig.LINGER_MS_CONFIG, 10);
        
        this.producer = new KafkaProducer<>(props);
    }
    
    public void sendSearchTerm(String term, double score) {
        try {
            SearchTerm searchTerm = new SearchTerm(term, score);
            String json = objectMapper.writeValueAsString(searchTerm);
            
            ProducerRecord<String, String> record = new ProducerRecord<>(
                KafkaConfig.getTopicName(),
                term,
                json
            );
            
            producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    System.err.println("Error sending message: " + exception.getMessage());
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error creating search term message: " + e.getMessage());
        }
    }
    
    public void close() {
        if (producer != null) {
            producer.flush();
            producer.close();
        }
    }
}
