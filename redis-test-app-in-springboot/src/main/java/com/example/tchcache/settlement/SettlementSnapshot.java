package com.example.tchcache.settlement;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** The two-value daily settlement snapshot kept in Redis. */
public record SettlementSnapshot( 
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal totalCredits,
        @NotNull @DecimalMin(value = "0.0", inclusive = true) BigDecimal totalDebits) {
}
