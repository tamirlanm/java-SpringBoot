package com.example.sis3.dto;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String owner,
        BigDecimal balance,
        String currency
) {
}