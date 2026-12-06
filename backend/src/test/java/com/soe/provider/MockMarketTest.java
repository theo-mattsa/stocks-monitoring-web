package com.soe.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.soe.domain.Quote;

class MockMarketTest {

    private static final Instant NOW = Instant.parse("2026-12-05T13:00:00Z");
    private static final double PETR4_BASE = 38.50;
    private static final long PETR4_VOLUME_PER_TICK = 900;

    @Test
    void confirmedScenarioRaisesPriceAndVolumeOnNextTick() {
        MockMarket market = new MockMarket(false);
        Quote before = petr4(market.nextTick(NOW));

        market.trigger("PETR4", DemoScenario.CONFIRMADO);
        Quote triggered = petr4(market.nextTick(NOW.plusSeconds(1)));

        assertThat(triggered.price()).isCloseTo(PETR4_BASE * 1.04, within(1e-9));
        assertThat(triggered.volume() - before.volume()).isEqualTo(5 * PETR4_VOLUME_PER_TICK);
    }

    @Test
    void riseScenarioMovesPriceWithNormalVolume() {
        MockMarket market = new MockMarket(false);
        Quote before = petr4(market.nextTick(NOW));

        market.trigger("PETR4", DemoScenario.ALTA);
        Quote triggered = petr4(market.nextTick(NOW.plusSeconds(1)));

        assertThat(triggered.price()).isCloseTo(PETR4_BASE * 1.04, within(1e-9));
        assertThat(triggered.volume() - before.volume()).isEqualTo(PETR4_VOLUME_PER_TICK);
    }

    @Test
    void dropScenarioLowersPrice() {
        MockMarket market = new MockMarket(false);
        market.nextTick(NOW);

        market.trigger("PETR4", DemoScenario.QUEDA);
        Quote triggered = petr4(market.nextTick(NOW.plusSeconds(1)));

        assertThat(triggered.price()).isCloseTo(PETR4_BASE * 0.96, within(1e-9));
    }

    @Test
    void volumeScenarioRaisesVolumeWithoutMovingPrice() {
        MockMarket market = new MockMarket(false);
        Quote before = petr4(market.nextTick(NOW));

        market.trigger("PETR4", DemoScenario.VOLUME);
        Quote triggered = petr4(market.nextTick(NOW.plusSeconds(1)));

        assertThat(triggered.price()).isCloseTo(PETR4_BASE, within(1e-9));
        assertThat(triggered.volume() - before.volume()).isEqualTo(5 * PETR4_VOLUME_PER_TICK);
    }

    @Test
    void scenarioIsAppliedOnlyOnce() {
        MockMarket market = new MockMarket(false);
        market.trigger("PETR4", DemoScenario.CONFIRMADO);
        Quote triggered = petr4(market.nextTick(NOW));

        Quote after = petr4(market.nextTick(NOW.plusSeconds(1)));

        assertThat(after.price()).isCloseTo(PETR4_BASE, within(PETR4_BASE * 0.005));
        assertThat(after.volume() - triggered.volume()).isEqualTo(PETR4_VOLUME_PER_TICK);
    }

    @Test
    void scenarioOnlyAffectsItsSymbol() {
        MockMarket market = new MockMarket(false);

        market.trigger("PETR4", DemoScenario.CONFIRMADO);
        List<Quote> quotes = market.nextTick(NOW);

        quotes.stream()
                .filter(quote -> !quote.symbol().equals("PETR4"))
                .forEach(quote -> assertThat(quote.price())
                        .isCloseTo(quote.previousClose(), within(quote.previousClose() * 0.005)));
    }

    @Test
    void withoutAutoSignalsTheMarketStaysCalm() {
        MockMarket market = new MockMarket(false);

        for (int tick = 0; tick < 40; tick++) {
            market.nextTick(NOW.plusSeconds(tick)).forEach(quote -> assertThat(quote.price())
                    .isCloseTo(quote.previousClose(), within(quote.previousClose() * 0.005)));
        }
    }

    @Test
    void withAutoSignalsPetr4RisesOnFirstTick() {
        MockMarket market = new MockMarket(true);

        Quote first = petr4(market.nextTick(NOW));

        assertThat(first.price()).isCloseTo(PETR4_BASE * 1.04, within(1e-9));
    }

    @Test
    void triggeringUnknownSymbolFails() {
        MockMarket market = new MockMarket(false);

        assertThatThrownBy(() -> market.trigger("XPTO3", DemoScenario.ALTA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("XPTO3");
    }

    private static Quote petr4(List<Quote> quotes) {
        return quotes.stream()
                .filter(quote -> quote.symbol().equals("PETR4"))
                .findFirst()
                .orElseThrow();
    }
}
