package com.soe.api;

import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.soe.config.KafkaConfig;
import com.soe.domain.events.MarketEvent;

@Component
public class MarketEventStore {

    private static final int MAX_EVENTS = 50;
    private final Deque<MarketEvent> events = new ConcurrentLinkedDeque<>();

    @KafkaListener(
            topics = KafkaConfig.MARKET_EVENTS_TOPIC,
            groupId = "${app.market-events.consumer-group:stocks-monitoring-dashboard}")
    public void receive(MarketEvent event) {
        events.addFirst(event);
        if (events.size() > MAX_EVENTS) {
            events.pollLast();
        }
    }

    public List<MarketEvent> latest() {
        return List.copyOf(events);
    }
}
