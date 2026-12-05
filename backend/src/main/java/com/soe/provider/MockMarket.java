package com.soe.provider;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.soe.domain.Quote;

@Component
public class MockMarket {

    private static final List<Stock> STOCKS = List.of(
            new Stock("PETR4", 38.50, 900),
            new Stock("VALE3", 62.30, 700),
            new Stock("ITUB4", 34.10, 500),
            new Stock("BBDC4", 14.20, 400));

    private final boolean autoSignals;
    private final long[] cumulativeVolumes = new long[STOCKS.size()];
    private final Map<String, DemoScenario> pendingScenarios = new ConcurrentHashMap<>();
    private long tick;

    public MockMarket(@Value("${app.mock-quote.auto-signals:true}") boolean autoSignals) {
        this.autoSignals = autoSignals;
    }

    public synchronized List<Quote> nextTick(Instant now) {
        long currentTick = tick++;
        List<Quote> quotes = new ArrayList<>(STOCKS.size());

        for (int i = 0; i < STOCKS.size(); i++) {
            Stock stock = STOCKS.get(i);
            double change = Math.sin(currentTick / 4.0 + i) * 0.005;
            long volumeMultiplier = 1;

            if (autoSignals) {
                boolean signalTick = currentTick % 20 == i * 5;
                if (signalTick) {
                    change = 0.04;
                    volumeMultiplier = 5;
                } else if (currentTick % 20 == (i * 5 + 10) % 20) {
                    change = -0.04;
                }
            }

            DemoScenario scenario = pendingScenarios.remove(stock.symbol());
            if (scenario != null) {
                change = scenario.priceChange();
                volumeMultiplier = scenario.volumeMultiplier();
            }

            cumulativeVolumes[i] += stock.volumePerTick() * volumeMultiplier;
            quotes.add(new Quote(
                    stock.symbol(),
                    now,
                    stock.basePrice() * (1 + change),
                    stock.basePrice(),
                    stock.basePrice() * 1.04,
                    stock.basePrice() * 0.96,
                    100_000 + cumulativeVolumes[i]));
        }
        return quotes;
    }

    public void trigger(String symbol, DemoScenario scenario) {
        boolean known = STOCKS.stream().anyMatch(stock -> stock.symbol().equals(symbol));
        if (!known) {
            throw new IllegalArgumentException("Unknown symbol: " + symbol);
        }
        pendingScenarios.put(symbol, scenario);
    }

    private record Stock(String symbol, double basePrice, long volumePerTick) {
    }
}
