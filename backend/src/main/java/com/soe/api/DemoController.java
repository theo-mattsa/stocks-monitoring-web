package com.soe.api;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.soe.provider.DemoScenario;
import com.soe.provider.MockMarket;

@RestController
public class DemoController {

    private final MockMarket market;

    public DemoController(MockMarket market) {
        this.market = market;
    }

    @PostMapping("/api/demo/{scenario}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public DemoTrigger trigger(@PathVariable String scenario, @RequestParam String symbol) {
        try {
            DemoScenario demoScenario = DemoScenario.fromSlug(scenario);
            market.trigger(symbol, demoScenario);
            return new DemoTrigger(symbol, demoScenario.name().toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    public record DemoTrigger(String symbol, String scenario) {
    }
}
