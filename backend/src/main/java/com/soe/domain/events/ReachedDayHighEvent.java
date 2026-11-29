package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReachedDayHighEvent(
        String symbol,
        double currentPrice,
        Instant timestamp) implements MarketEvent {

    @Override
    @JsonProperty("type")
    public String getType() {
        return "DAY_HIGH_REACHED";
    }
}
