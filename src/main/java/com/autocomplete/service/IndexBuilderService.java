package com.autocomplete.service;

import com.autocomplete.config.RedisConfig;
import com.autocomplete.model.SearchTerm;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.ArrayList;
import java.util.List;

public class IndexBuilderService {
    
    private final JedisPool jedisPool;
    private static final String PREFIX_KEY_TEMPLATE = "prefix:%s";
    private static final int MAX_PREFIX_LENGTH = 10;
    
    public IndexBuilderService() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(20);
        poolConfig.setMaxIdle(10);
        poolConfig.setMinIdle(5);
        
        this.jedisPool = new JedisPool(
            poolConfig,
            RedisConfig.getHost(),
            RedisConfig.getPort(),
            RedisConfig.getTimeout()
        );
    }
    
    public void indexSearchTerm(SearchTerm searchTerm) {
        if (searchTerm.getTerm() == null || searchTerm.getTerm().isEmpty()) {
            return;
        }
        
        String term = searchTerm.getTerm().toLowerCase();
        double score = searchTerm.getScore();
        
        List<String> prefixes = generatePrefixes(term);
        
        try (Jedis jedis = jedisPool.getResource()) {
            for (String prefix : prefixes) {
                String key = String.format(PREFIX_KEY_TEMPLATE, prefix);
                // Add term to sorted set with score
                jedis.zadd(key, score, term);
                
                // Trim to keep only top 100 items per prefix to control memory
                long size = jedis.zcard(key);
                if (size > 100) {
                    jedis.zremrangeByRank(key, 0, (int)(size - 101));
                }
            }
            
            System.out.println("Indexed: " + term + " with score " + score);
        } catch (Exception e) {
            System.err.println("Error indexing search term: " + e.getMessage());
        }
    }
    
    private List<String> generatePrefixes(String term) {
        List<String> prefixes = new ArrayList<>();
        int maxLength = Math.min(term.length(), MAX_PREFIX_LENGTH);
        
        // Generate all prefixes from length 2 onwards
        for (int i = 2; i <= maxLength; i++) {
            prefixes.add(term.substring(0, i));
        }
        
        return prefixes;
    }
    
    public void incrementScore(String term, double increment) {
        if (term == null || term.isEmpty()) {
            return;
        }
        
        term = term.toLowerCase();
        List<String> prefixes = generatePrefixes(term);
        
        try (Jedis jedis = jedisPool.getResource()) {
            for (String prefix : prefixes) {
                String key = String.format(PREFIX_KEY_TEMPLATE, prefix);
                jedis.zincrby(key, increment, term);
            }
            System.out.println("Incremented score for: " + term);
        } catch (Exception e) {
            System.err.println("Error incrementing score: " + e.getMessage());
        }
    }
    
    public void close() {
        if (jedisPool != null) {
            jedisPool.close();
        }
    }
}
