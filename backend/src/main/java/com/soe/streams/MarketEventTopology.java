package com.soe.streams;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.JoinWindows;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.StreamJoined;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

import com.soe.config.KafkaConfig;
import com.soe.domain.Quote;
import com.soe.domain.events.MarketEvent;
import com.soe.domain.events.ReachedDayHighEvent;
import com.soe.domain.events.ReachedDayLowEvent;
import com.soe.domain.events.SignificantPriceChangeEvent;
import com.soe.domain.events.VolumeConfirmedMoveEvent;
import com.soe.domain.events.VolumeSurgeEvent;

@Configuration
@EnableKafkaStreams
public class MarketEventTopology {

        private static final Duration PRICE_SIGNAL_DURATION = Duration.ofSeconds(30);
        private final Duration eventCooldown;
        private final ConcurrentHashMap<String, Instant> lastEmittedAt = new ConcurrentHashMap<>();

        public MarketEventTopology(@Value("${app.market-events.event-cooldown:5m}") Duration eventCooldown) {
                this.eventCooldown = eventCooldown;
        }

        @Bean
        KStream<String, Quote> marketEventStream(
                        StreamsBuilder streamsBuilder,
                        @Value("${app.market-events.significant-change-threshold:0.03}") double changeThreshold,
                        @Value("${app.market-events.volume-surge-factor:2.5}") double volumeSurgeFactor) {

                JsonSerde<Quote> quoteSerde = new JsonSerde<>(Quote.class);
                JsonSerde<MarketEvent> eventSerde = new JsonSerde<>(MarketEvent.class);

                // Stream de cotações
                KStream<String, Quote> quotes = createQuoteStream(streamsBuilder, quoteSerde);

                // Evento de mudança de preço significativo
                KStream<String, SignificantPriceChangeEvent> priceChanges = detectSignificantPriceChanges(quotes,
                                changeThreshold);
                publishEvents(priceChanges, eventSerde);

                // Verifica se o preço está próximo do limite diário (alta ou baixa)
                publishDayBoundaryEvents(quotes, eventSerde);

                // Evento de surto de volume
                KStream<String, VolumeSurgeEvent> volumeSurges = detectVolumeSurges(quotes, quoteSerde, volumeSurgeFactor);
                publishEvents(volumeSurges, eventSerde);

                // Evento de movimento confirmado por volume
                publishVolumeConfirmedMoves(priceChanges, volumeSurges, eventSerde);

                return quotes;
        }

        private KStream<String, Quote> createQuoteStream(
                        StreamsBuilder streamsBuilder, JsonSerde<Quote> quoteSerde) {
                return streamsBuilder.stream(
                                KafkaConfig.QUOTES_TOPIC,
                                Consumed.with(Serdes.String(), quoteSerde))
                                .filter((key, quote) -> quote != null
                                                && quote.symbol() != null
                                                && quote.timestamp() != null
                                                && Double.isFinite(quote.price())
                                                && quote.price() > 0)
                                .selectKey((key, quote) -> quote.symbol());
        }

        private KStream<String, SignificantPriceChangeEvent> detectSignificantPriceChanges(
                        KStream<String, Quote> quotes, double changeThreshold) {
                return quotes
                                .filter((key, quote) -> quote.previousClose() != null && quote.previousClose() > 0)
                                .mapValues((symbol, quote) -> {
                                        double change = (quote.price() - quote.previousClose()) / quote.previousClose();
                                        return Math.abs(change) >= changeThreshold
                                                        ? new SignificantPriceChangeEvent(
                                                                        symbol,
                                                                        quote.previousClose(),
                                                                        quote.price(),
                                                                        change,
                                                                        quote.timestamp().minus(PRICE_SIGNAL_DURATION),
                                                                        quote.timestamp().plus(PRICE_SIGNAL_DURATION),
                                                                        quote.timestamp())
                                                        : null;
                                })
                                .filter((key, event) -> event != null);
        }

        private void publishDayBoundaryEvents(
                        KStream<String, Quote> quotes, JsonSerde<MarketEvent> eventSerde) {
                KStream<String, MarketEvent> dayBoundaryEvents = quotes
                                .filter((key, quote) -> isNearDayBoundary(quote))
                                .<MarketEvent>mapValues((symbol, quote) -> quote.price() >= quote.dayHigh() * 0.998
                                                ? new ReachedDayHighEvent(symbol, quote.price(), quote.timestamp())
                                                : new ReachedDayLowEvent(symbol, quote.price(), quote.timestamp()));

                publishEvents(dayBoundaryEvents, eventSerde);
        }

        private KStream<String, VolumeSurgeEvent> detectVolumeSurges(
                        KStream<String, Quote> quotes, JsonSerde<Quote> quoteSerde, double volumeSurgeFactor) {
                return quotes
                                .filter((key, quote) -> quote.volume() != null && quote.volume() >= 0)
                                .groupByKey(Grouped.with(Serdes.String(), quoteSerde))
                                .aggregate(
                                                VolumeStatsRecord::empty,
                                                (symbol, quote, stats) -> stats.add(quote, volumeSurgeFactor),
                                                Materialized.with(Serdes.String(),
                                                                new JsonSerde<>(VolumeStatsRecord.class)))
                                .toStream()
                                .filter((symbol, stats) -> stats.surge())
                                .mapValues((symbol, stats) -> new VolumeSurgeEvent(
                                                symbol,
                                                stats.currentIntervalVolume(),
                                                stats.previousAverageIntervalVolume(),
                                                stats.intervalStart(),
                                                stats.intervalEnd(),
                                                stats.intervalEnd()));
        }

        private void publishVolumeConfirmedMoves(
                        KStream<String, SignificantPriceChangeEvent> priceChanges,
                        KStream<String, VolumeSurgeEvent> volumeSurges,
                        JsonSerde<MarketEvent> eventSerde) {

                KStream<String, VolumeConfirmedMoveEvent> confirmedMoves = priceChanges
                                .join(
                                                volumeSurges,
                                                (price, volume) -> isDuring(
                                                                volume.intervalStart(),
                                                                volume.intervalEnd(),
                                                                price.intervalStart(),
                                                                price.intervalEnd())
                                                                                ? new VolumeConfirmedMoveEvent(
                                                                                                price.symbol(),
                                                                                                price.previousPrice(),
                                                                                                price.currentPrice(),
                                                                                                price.changePercent(),
                                                                                                volume.intervalVolume(),
                                                                                                volume.averageIntervalVolume(),
                                                                                                volume.intervalStart(),
                                                                                                volume.intervalEnd(),
                                                                                                price.timestamp())
                                                                                : null,
                                                JoinWindows.ofTimeDifferenceAndGrace(
                                                                PRICE_SIGNAL_DURATION, Duration.ofSeconds(5)),
                                                StreamJoined.with(
                                                                Serdes.String(),
                                                                new JsonSerde<>(SignificantPriceChangeEvent.class),
                                                                new JsonSerde<>(VolumeSurgeEvent.class)))
                                .filter((symbol, event) -> event != null);
                publishEvents(confirmedMoves, eventSerde);
        }

        private <T extends MarketEvent> void publishEvents(
                        KStream<String, T> events, JsonSerde<MarketEvent> eventSerde) {
                events
                                .filter((symbol, event) -> shouldEmit(event))
                                .mapValues(event -> (MarketEvent) event)
                                .to(KafkaConfig.MARKET_EVENTS_TOPIC, Produced.with(Serdes.String(), eventSerde));
        }

        private boolean shouldEmit(MarketEvent event) {
                String key = event.symbol() + ":" + event.getType();
                Instant now = event.timestamp() != null ? event.timestamp() : Instant.now();
                Instant updated = lastEmittedAt.compute(key, (k, lastTime) -> {
                        if (lastTime == null || Duration.between(lastTime, now).compareTo(eventCooldown) >= 0) {
                                return now;
                        }
                        return lastTime;
                });
                return updated.equals(now);
        }

        private boolean isNearDayBoundary(Quote quote) {
                return quote.dayHigh() != null
                                && quote.dayHigh() > 0
                                && quote.dayLow() != null
                                && quote.dayLow() > 0
                                && (quote.price() >= quote.dayHigh() * 0.998
                                                || quote.price() <= quote.dayLow() * 1.002);
        }

        private boolean isDuring(Instant innerStart, Instant innerEnd, Instant outerStart, Instant outerEnd) {
                return innerStart.isAfter(outerStart)
                                && innerEnd.isBefore(outerEnd);
        }
}
