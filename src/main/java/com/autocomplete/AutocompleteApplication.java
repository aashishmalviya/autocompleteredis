package com.autocomplete;

import com.autocomplete.controller.AutocompleteController;
import com.autocomplete.service.IndexBuilderService;
import com.autocomplete.service.KafkaConsumerService;
import com.autocomplete.producer.SearchTermProducer;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Scanner;
import java.util.concurrent.Executors;

public class AutocompleteApplication {
    
    public static void main(String[] args) throws IOException {
        System.out.println("Starting Autocomplete Application...");
        
        // Initialize services
        IndexBuilderService indexBuilder = new IndexBuilderService();
        KafkaConsumerService kafkaConsumer = new KafkaConsumerService(indexBuilder);
        SearchTermProducer producer = new SearchTermProducer();
        
        // Start Kafka consumer in background
        Thread consumerThread = new Thread(kafkaConsumer);
        consumerThread.setDaemon(true);
        consumerThread.start();
        
        // Load initial data
        System.out.println("Loading initial search terms...");
        loadInitialData(producer);
        
        // Start HTTP server
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/autocomplete", new AutocompleteController(indexBuilder));
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        
        System.out.println("HTTP Server started on port " + port);
        System.out.println("Try: http://localhost:8080/autocomplete?q=jav");
        System.out.println("\nCommands:");
        System.out.println("  add <term> <score> - Add a new search term");
        System.out.println("  exit - Shutdown application");
        
        // Interactive CLI
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();
            
            if (input.equals("exit")) {
                break;
            } else if (input.startsWith("add ")) {
                String[] parts = input.split(" ");
                if (parts.length >= 3) {
                    String term = parts[1];
                    double score = Double.parseDouble(parts[2]);
                    producer.sendSearchTerm(term, score);
                    System.out.println("Added: " + term + " with score " + score);
                } else {
                    System.out.println("Usage: add <term> <score>");
                }
            }
        }
        
        // Cleanup
        server.stop(0);
        kafkaConsumer.shutdown();
        producer.close();
        scanner.close();
        System.out.println("Application stopped.");
    }
    
    private static void loadInitialData(SearchTermProducer producer) {
        String[] terms = {
            "java", "javascript", "python", "programming", "project",
            "redis", "kafka", "database", "distributed", "docker",
            "algorithm", "data structure", "spring boot", "react",
            "angular", "nodejs", "typescript", "kubernetes", "microservices",
            "api", "rest", "graphql", "mongodb", "postgresql", "mysql"
        };
        
        for (int i = 0; i < terms.length; i++) {
            producer.sendSearchTerm(terms[i], 100.0 + i * 10);
        }
        
        // Wait for messages to be processed
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("Initial data loaded: " + terms.length + " terms");
    }
}
