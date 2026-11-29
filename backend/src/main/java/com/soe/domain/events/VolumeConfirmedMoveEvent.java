package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VolumeConfirmedMoveEvent(
        String symbol,
        double previousPrice,
        double currentPrice,
        double changePercent,
        long intervalVolume,
        double averageIntervalVolume,
        Instant intervalStart,
        Instant intervalEnd,
        Instant timestamp) implements MarketEvent {

    @Override
    @JsonProperty("type")
    public String getType() {
        return "VOLUME_CONFIRMED_MOVE";
    }
}
