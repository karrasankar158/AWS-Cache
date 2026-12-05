package com.example.tchcache.settlement;

import java.time.LocalDate;

public record SettlementResponse(
        LocalDate date,
        SettlementSnapshot settlement,
        long ttlSeconds) {
}
