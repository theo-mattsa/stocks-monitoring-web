package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReachedDayLowEvent(
        String symbol,
        double currentPrice,
        Instant timestamp) implements MarketEvent {

    @Override
    @JsonProperty("type")
    public String getType() {
        return "DAY_LOW_REACHED";
    }
}
