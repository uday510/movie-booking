package com.app.moviebooking.domain;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public enum SeatCategory {
    SILVER (new BigDecimal("150")),
    GOLD (new BigDecimal("250")),
    PREMIUM (new BigDecimal("400"));

    final BigDecimal basePrice;
    SeatCategory(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

}
