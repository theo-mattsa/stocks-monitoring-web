package com.soe.api;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.soe.config.KafkaConfig;
import com.soe.domain.Quote;

@Component
public class QuoteStore {

    private final ConcurrentHashMap<String, Quote> latestQuotes = new ConcurrentHashMap<>();

    @KafkaListener(
            topics = KafkaConfig.QUOTES_TOPIC,
            groupId = "stocks-monitoring-quotes",
            containerFactory = "quoteKafkaListenerContainerFactory")
    public void receive(Quote quote) {
        latestQuotes.put(quote.symbol(), quote);
    }

    public List<Quote> latest() {
        return latestQuotes.values().stream()
                .sorted(Comparator.comparing(Quote::symbol))
                .toList();
    }
}
