package com.autocomplete.model;

public class SuggestionRequest {
    private String query;
    private int limit;
    
    public SuggestionRequest(String query, int limit) {
        this.query = query;
        this.limit = limit;
    }
    
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public int getLimit() {
        return limit;
    }
    
    public void setLimit(int limit) {
        this.limit = limit;
    }
}
