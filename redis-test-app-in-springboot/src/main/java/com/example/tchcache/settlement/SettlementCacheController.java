package com.example.tchcache.settlement;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/settlements")
public class SettlementCacheController {

    private final SettlementCacheService service;

    public SettlementCacheController(SettlementCacheService service) {
        this.service = service;
    }

    @PutMapping("/{date}")
    public SettlementResponse save(
            @PathVariable LocalDate date,
            @Valid @RequestBody SettlementSnapshot snapshot,
            @RequestParam(required = false) Long ttlSeconds) {
        return service.save(date, snapshot, ttlSeconds);
    }

    @GetMapping("/{date}")
    public ResponseEntity<SettlementSnapshot> get(@PathVariable LocalDate date) {
        return service.get(date)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{date}")
    public ResponseEntity<Void> delete(@PathVariable LocalDate date) {
        return service.delete(date)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
