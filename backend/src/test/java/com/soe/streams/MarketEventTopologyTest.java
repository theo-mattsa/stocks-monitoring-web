package com.soe.streams;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.kafka.support.serializer.JsonSerde;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.soe.config.KafkaConfig;
import com.soe.domain.Quote;

class MarketEventTopologyTest {

    private static final Instant START = Instant.parse("2026-12-05T13:00:00Z");
    private static final ObjectMapper JSON = new ObjectMapper();

    @TempDir
    Path stateDir;

    private TopologyTestDriver driver;
    private JsonSerde<Quote> quoteSerde;
    private TestInputTopic<String, Quote> quotes;
    private TestOutputTopic<String, String> events;

    @AfterEach
    void closeDriver() {
        if (driver != null) {
            driver.close();
        }
        if (quoteSerde != null) {
            quoteSerde.close();
        }
    }

    @Test
    void significantRiseEmitsPriceChangeAndDayHigh() {
        start(Duration.ofMinutes(5));

        send(quote(START, 104.0, 100_000));

        assertThat(eventTypes()).containsExactlyInAnyOrder("SIGNIFICANT_PRICE_CHANGE", "DAY_HIGH_REACHED");
    }

    @Test
    void significantDropEmitsPriceChangeAndDayLow() {
        start(Duration.ofMinutes(5));

        send(quote(START, 96.0, 100_000));

        assertThat(eventTypes()).containsExactlyInAnyOrder("SIGNIFICANT_PRICE_CHANGE", "DAY_LOW_REACHED");
    }

    @Test
    void smallMoveEmitsNothing() {
        start(Duration.ofMinutes(5));

        send(quote(START, 100.5, 100_000));

        assertThat(eventTypes()).isEmpty();
    }

    @Test
    void volumeSurgeWithoutPriceMoveEmitsOnlyVolumeSurge() {
        start(Duration.ofMinutes(5));
        warmUpVolume();

        send(quote(START.plusSeconds(6), 100.0, 100_000 + 5 * 900 + 4_500));

        assertThat(eventTypes()).containsExactly("VOLUME_SURGE");
    }

    @Test
    void priceMoveWithVolumeSurgeEmitsConfirmedMove() {
        start(Duration.ofMinutes(5));
        warmUpVolume();

        send(quote(START.plusSeconds(6), 104.0, 100_000 + 5 * 900 + 4_500));

        assertThat(eventTypes()).containsExactlyInAnyOrder(
                "SIGNIFICANT_PRICE_CHANGE", "DAY_HIGH_REACHED", "VOLUME_SURGE", "VOLUME_CONFIRMED_MOVE");
    }

    @Test
    void volumeSurgeNeedsFiveObservedIntervals() {
        start(Duration.ofMinutes(5));
        send(quote(START, 100.0, 100_000));
        for (int i = 1; i <= 4; i++) {
            send(quote(START.plusSeconds(i), 100.0, 100_000 + i * 900L));
        }

        send(quote(START.plusSeconds(5), 100.0, 100_000 + 4 * 900 + 4_500));

        assertThat(eventTypes()).isEmpty();
    }

    @Test
    void repeatedEventInsideCooldownIsSuppressed() {
        start(Duration.ofMinutes(5));

        send(quote(START, 104.0, 100_000));
        send(quote(START.plusSeconds(20), 104.0, 100_000));

        assertThat(eventTypes()).filteredOn("SIGNIFICANT_PRICE_CHANGE"::equals).hasSize(1);
    }

    @Test
    void repeatedEventAfterConfiguredCooldownIsEmittedAgain() {
        start(Duration.ofSeconds(10));

        send(quote(START, 104.0, 100_000));
        send(quote(START.plusSeconds(20), 104.0, 100_000));

        assertThat(eventTypes()).filteredOn("SIGNIFICANT_PRICE_CHANGE"::equals).hasSize(2);
    }

    private void start(Duration cooldown) {
        StreamsBuilder builder = new StreamsBuilder();
        new MarketEventTopology(cooldown).marketEventStream(builder, 0.03, 2.5);

        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "market-event-topology-test");
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "unused:9092");
        properties.put(StreamsConfig.STATESTORE_CACHE_MAX_BYTES_CONFIG, 0);
        properties.put(StreamsConfig.STATE_DIR_CONFIG, stateDir.toString());
        driver = new TopologyTestDriver(builder.build(), properties);
        quoteSerde = new JsonSerde<>(Quote.class);

        quotes = driver.createInputTopic(
                KafkaConfig.QUOTES_TOPIC, new StringSerializer(), quoteSerde.serializer());
        events = driver.createOutputTopic(
                KafkaConfig.MARKET_EVENTS_TOPIC, new StringDeserializer(), new StringDeserializer());
    }

    private void warmUpVolume() {
        send(quote(START, 100.0, 100_000));
        for (int i = 1; i <= 5; i++) {
            send(quote(START.plusSeconds(i), 100.0, 100_000 + i * 900L));
        }
    }

    private void send(Quote quote) {
        quotes.pipeInput(quote.symbol(), quote, quote.timestamp());
    }

    private List<String> eventTypes() {
        return events.readValuesToList().stream()
                .map(MarketEventTopologyTest::typeOf)
                .toList();
    }

    private static String typeOf(String eventJson) {
        try {
            return JSON.readTree(eventJson).get("type").asText();
        } catch (Exception e) {
            throw new IllegalStateException("Invalid event JSON: " + eventJson, e);
        }
    }

    private static Quote quote(Instant timestamp, double price, long volume) {
        return new Quote("PETR4", timestamp, price, 100.0, 104.0, 96.0, volume);
    }
}
