package com.soe.domain;

import java.time.Instant;

public record Quote(
        String symbol,
        Instant timestamp,
        double price,
        Double previousClose,
        Double dayHigh,
        Double dayLow,
        Long volume) {
}
