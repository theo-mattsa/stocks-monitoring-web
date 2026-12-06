package com.soe.provider;

import java.util.Arrays;
import java.util.Locale;

public enum DemoScenario {
    ALTA(0.04, 1),
    QUEDA(-0.04, 1),
    VOLUME(0.0, 5),
    CONFIRMADO(0.04, 5);

    private final double priceChange;
    private final long volumeMultiplier;

    DemoScenario(double priceChange, long volumeMultiplier) {
        this.priceChange = priceChange;
        this.volumeMultiplier = volumeMultiplier;
    }

    public static DemoScenario fromSlug(String slug) {
        return Arrays.stream(values())
                .filter(scenario -> scenario.name().equals(slug.toUpperCase(Locale.ROOT)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown demo scenario: " + slug));
    }

    public double priceChange() {
        return priceChange;
    }

    public long volumeMultiplier() {
        return volumeMultiplier;
    }
}
