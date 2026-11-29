package com.soe.streams;
import java.time.Instant;

import com.soe.domain.Quote;

public record VolumeStatsRecord(
        long lastCumulativeVolume,
        long samples,
        double averageIntervalVolume,
        double previousAverageIntervalVolume,
        long currentIntervalVolume,
        Instant intervalStart,
        Instant intervalEnd,
        boolean surge) {

    public static VolumeStatsRecord empty() {
        return new VolumeStatsRecord(0, 0, 0, 0, 0, null, null, false);
    }

    public VolumeStatsRecord add(Quote quote, double surgeFactor) {
        if (intervalEnd == null || quote.volume() < lastCumulativeVolume) {
            return new VolumeStatsRecord(
                    quote.volume(), 0, 0, 0, 0, quote.timestamp(), quote.timestamp(), false);
        }

        long intervalVolume = quote.volume() - lastCumulativeVolume;
        boolean isSurge = samples >= 5
                && averageIntervalVolume > 0
                && intervalVolume >= averageIntervalVolume * surgeFactor;
        double updatedAverage = (averageIntervalVolume * samples + intervalVolume) / (samples + 1);

        return new VolumeStatsRecord(
                quote.volume(),
                samples + 1,
                updatedAverage,
                averageIntervalVolume,
                intervalVolume,
                intervalEnd,
                quote.timestamp(),
                isSurge);
    }
}
