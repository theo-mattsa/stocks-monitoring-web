package com.soe.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soe.domain.Quote;

@RestController
public class QuoteController {

    private final QuoteStore quoteStore;

    public QuoteController(QuoteStore quoteStore) {
        this.quoteStore = quoteStore;
    }

    @GetMapping("/api/quotes")
    public List<Quote> latestQuotes() {
        return quoteStore.latest();
    }
}
