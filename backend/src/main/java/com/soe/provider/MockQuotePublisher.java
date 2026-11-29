package com.soe.provider;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.soe.config.KafkaConfig;
import com.soe.domain.Quote;

@Component
public class MockQuotePublisher {

    private static final Logger log = LoggerFactory.getLogger(MockQuotePublisher.class);
    private static final List<Stock> STOCKS = List.of(
            new Stock("PETR4", 38.50, 900),
            new Stock("VALE3", 62.30, 700),
            new Stock("ITUB4", 34.10, 500),
            new Stock("BBDC4", 14.20, 400));

    private final KafkaTemplate<String, Quote> kafkaTemplate;
    private final long[] cumulativeVolumes = new long[STOCKS.size()];
    private long tick;

    public MockQuotePublisher(KafkaTemplate<String, Quote> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedRateString = "${app.mock-quote.interval-ms:1000}")
    public void publishQuotes() {
        long currentTick = tick++;

        for (int i = 0; i < STOCKS.size(); i++) {
            Stock stock = STOCKS.get(i);
            double change = Math.sin(currentTick / 4.0 + i) * 0.005;

            boolean signalTick = currentTick % 20 == i * 5;
            if (signalTick) {
                change = 0.04;
            } else if (currentTick % 20 == (i * 5 + 10) % 20) {
                change = -0.04;
            }

            double price = stock.basePrice() * (1 + change);
            long volumeIncrement = stock.volumePerTick() * (signalTick ? 5 : 1);
            cumulativeVolumes[i] += volumeIncrement;
            Quote quote = new Quote(
                    stock.symbol(),
                    Instant.now(),
                    price,
                    stock.basePrice(),
                    stock.basePrice() * 1.04,
                    stock.basePrice() * 0.96,
                    100_000 + cumulativeVolumes[i]);

            kafkaTemplate.send(KafkaConfig.QUOTES_TOPIC, stock.symbol(), quote)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.warn("Could not publish quote for {}", stock.symbol(), error);
                        }
                    });
        }
    }

    private record Stock(String symbol, double basePrice, long volumePerTick) {
    }
}
