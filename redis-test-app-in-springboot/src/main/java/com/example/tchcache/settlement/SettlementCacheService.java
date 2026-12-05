package com.example.tchcache.settlement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class SettlementCacheService {

    private static final String KEY_PREFIX = "tch:settlement:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final long defaultTtlSeconds;

    public SettlementCacheService(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${app.redis.ttl-seconds:86400}") long defaultTtlSeconds) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.defaultTtlSeconds = defaultTtlSeconds;
    }

    public SettlementResponse save(LocalDate date, SettlementSnapshot snapshot, Long requestedTtlSeconds) {
        long ttlSeconds = requestedTtlSeconds == null ? defaultTtlSeconds : requestedTtlSeconds;
        if (ttlSeconds <= 0) {
            throw new ResponseStatusException(BAD_REQUEST, "ttlSeconds must be greater than zero");
        }

        try {
            String json = objectMapper.writeValueAsString(snapshot);
            redisTemplate.opsForValue().set(keyFor(date), json, Duration.ofSeconds(ttlSeconds));
            return new SettlementResponse(date, snapshot, ttlSeconds);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize settlement snapshot", e);
        }
    }

    public Optional<SettlementSnapshot> get(LocalDate date) {
        String json = redisTemplate.opsForValue().get(keyFor(date));
        if (json == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(json, SettlementSnapshot.class));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not deserialize settlement snapshot", e);
        }
    }

    public boolean delete(LocalDate date) {
        return Boolean.TRUE.equals(redisTemplate.delete(keyFor(date)));
    }

    private String keyFor(LocalDate date) {
        return KEY_PREFIX + date;
    }
}
