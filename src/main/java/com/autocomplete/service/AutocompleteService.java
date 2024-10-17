package com.autocomplete.service;

import com.autocomplete.config.RedisConfig;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AutocompleteService {
    
    private final JedisPool jedisPool;
    private static final String PREFIX_KEY_TEMPLATE = "prefix:%s";
    
    public AutocompleteService() {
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
    
    public List<String> getSuggestions(String prefix, int limit) {
        if (prefix == null || prefix.length() < 2) {
            return new ArrayList<>();
        }
        
        prefix = prefix.toLowerCase();
        String key = String.format(PREFIX_KEY_TEMPLATE, prefix);
        
        try (Jedis jedis = jedisPool.getResource()) {
            // Get top N items from sorted set (highest scores first)
            Set<String> results = jedis.zrevrange(key, 0, limit - 1);
            return new ArrayList<>(results);
        } catch (Exception e) {
            System.err.println("Error getting suggestions: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public void close() {
        if (jedisPool != null) {
            jedisPool.close();
        }
    }
}
