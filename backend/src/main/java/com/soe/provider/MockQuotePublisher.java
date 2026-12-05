package com.soe.provider;

import java.time.Instant;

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

    private final KafkaTemplate<String, Quote> kafkaTemplate;
    private final MockMarket market;

    public MockQuotePublisher(KafkaTemplate<String, Quote> kafkaTemplate, MockMarket market) {
        this.kafkaTemplate = kafkaTemplate;
        this.market = market;
    }

    @Scheduled(fixedRateString = "${app.mock-quote.interval-ms:1000}")
    public void publishQuotes() {
        for (Quote quote : market.nextTick(Instant.now())) {
            kafkaTemplate.send(KafkaConfig.QUOTES_TOPIC, quote.symbol(), quote)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.warn("Could not publish quote for {}", quote.symbol(), error);
                        }
                    });
        }
    }
}
