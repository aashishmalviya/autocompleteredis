package com.autocomplete.controller;

import com.autocomplete.service.AutocompleteService;
import com.autocomplete.service.IndexBuilderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AutocompleteController implements HttpHandler {
    
    private final AutocompleteService autocompleteService;
    private final IndexBuilderService indexBuilder;
    private final ObjectMapper objectMapper;
    
    public AutocompleteController(IndexBuilderService indexBuilder) {
        this.indexBuilder = indexBuilder;
        this.autocompleteService = new AutocompleteService();
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            handleGetSuggestions(exchange);
        } else {
            sendResponse(exchange, 405, "Method not allowed");
        }
    }
    
    private void handleGetSuggestions(HttpExchange exchange) throws IOException {
        URI uri = exchange.getRequestURI();
        Map<String, String> params = parseQueryParams(uri.getQuery());
        
        String query = params.getOrDefault("q", "");
        int limit = Integer.parseInt(params.getOrDefault("limit", "10"));
        
        if (query.isEmpty()) {
            sendResponse(exchange, 400, "Query parameter 'q' is required");
            return;
        }
        
        List<String> suggestions = autocompleteService.getSuggestions(query, limit);
        
        Map<String, Object> response = new HashMap<>();
        response.put("query", query);
        response.put("suggestions", suggestions);
        response.put("count", suggestions.size());
        
        String jsonResponse = objectMapper.writeValueAsString(response);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(jsonResponse.getBytes());
        }
    }
    
    private void sendResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        exchange.sendResponseHeaders(statusCode, message.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(message.getBytes());
        }
    }
    
    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return params;
        }
        
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
        return params;
    }
}
