package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VolumeSurgeEvent(
        String symbol,
        long intervalVolume,
        double averageIntervalVolume,
        Instant intervalStart,
        Instant intervalEnd,
        Instant timestamp) implements MarketEvent {

    @Override
    @JsonProperty("type")
    public String getType() {
        return "VOLUME_SURGE";
    }
}
