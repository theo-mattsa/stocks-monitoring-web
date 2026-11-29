package com.soe.streams;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.StreamsBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;

import com.soe.config.KafkaConfig;
import com.soe.domain.Quote;
import com.soe.domain.events.MarketEvent;
import com.soe.domain.events.SignificantPriceChangeEvent;

@Configuration
@EnableKafkaStreams
public class MarketEventTopology {

    @Bean
    KStream<String, Quote> significantPriceChangeDetector(
            StreamsBuilder streamsBuilder,
            @Value("${app.market-events.significant-change-threshold:0.03}") double threshold) {
        JsonSerde<Quote> quoteSerde = new JsonSerde<>(Quote.class);
        JsonSerde<MarketEvent> eventSerde = new JsonSerde<>(MarketEvent.class);

        KStream<String, Quote> quotes = streamsBuilder.stream(
                KafkaConfig.QUOTES_TOPIC,
                Consumed.with(Serdes.String(), quoteSerde));

        quotes.filter((key, quote) -> quote != null
                        && quote.symbol() != null
                        && quote.price() > 0
                        && quote.previousClose() != null
                        && quote.previousClose() > 0)
                .filter((key, quote) -> Math.abs(
                        (quote.price() - quote.previousClose()) / quote.previousClose()) >= threshold)
                .<MarketEvent>mapValues(quote -> {
                    double changePercent = (quote.price() - quote.previousClose()) / quote.previousClose();
                    return new SignificantPriceChangeEvent(
                            quote.symbol(),
                            quote.previousClose(),
                            quote.price(),
                            changePercent,
                            quote.timestamp());
                })
                .to(KafkaConfig.MARKET_EVENTS_TOPIC, Produced.with(Serdes.String(), eventSerde));

        return quotes;
    }
}
