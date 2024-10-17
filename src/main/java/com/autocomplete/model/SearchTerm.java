package com.autocomplete.model;

public class SearchTerm {
    private String term;
    private double score;
    private long timestamp;
    
    public SearchTerm() {
    }
    
    public SearchTerm(String term, double score) {
        this.term = term;
        this.score = score;
        this.timestamp = System.currentTimeMillis();
    }
    
    public String getTerm() {
        return term;
    }
    
    public void setTerm(String term) {
        this.term = term;
    }
    
    public double getScore() {
        return score;
    }
    
    public void setScore(double score) {
        this.score = score;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return "SearchTerm{term='" + term + "', score=" + score + ", timestamp=" + timestamp + "}";
    }
}
