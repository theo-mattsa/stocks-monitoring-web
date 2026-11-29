package com.soe.domain.events;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ReachedDayHighEvent.class, name = "DAY_HIGH_REACHED"),
        @JsonSubTypes.Type(value = ReachedDayLowEvent.class, name = "DAY_LOW_REACHED"),
        @JsonSubTypes.Type(value = SignificantPriceChangeEvent.class, name = "SIGNIFICANT_PRICE_CHANGE"),
        @JsonSubTypes.Type(value = VolumeSurgeEvent.class, name = "VOLUME_SURGE"),
        @JsonSubTypes.Type(value = VolumeConfirmedMoveEvent.class, name = "VOLUME_CONFIRMED_MOVE")
})
@JsonIgnoreProperties(ignoreUnknown = true)
public interface MarketEvent {
    String getType();

    String symbol();

    Instant timestamp();
}
