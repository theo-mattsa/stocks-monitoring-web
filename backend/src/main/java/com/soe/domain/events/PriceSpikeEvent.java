package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PriceSpikeEvent(
        String symbol,
        double currentPrice,
        double windowAveragePrice,
        double deviationPercent,
        Instant timestamp) implements MarketEvent {

    @Override
    @JsonProperty("type")
    public String getType() {
        return "WINDOW_PRICE_SPIKE";
    }
}
