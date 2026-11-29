package com.soe.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soe.domain.events.MarketEvent;

@RestController
public class MarketEventController {

    private final MarketEventStore eventStore;

    public MarketEventController(MarketEventStore eventStore) {
        this.eventStore = eventStore;
    }

    @GetMapping("/api/events")
    public List<MarketEvent> latestEvents() {
        return eventStore.latest();
    }
}
