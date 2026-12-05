package com.soe.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.soe.domain.Quote;
import com.soe.provider.MockMarket;

@WebMvcTest(controllers = DemoController.class, properties = "app.mock-quote.auto-signals=false")
@Import(MockMarket.class)
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockMarket market;

    @Test
    void triggersScenarioOnNextQuoteOfSymbol() throws Exception {
        mockMvc.perform(post("/api/demo/confirmado").param("symbol", "PETR4"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.symbol").value("PETR4"))
                .andExpect(jsonPath("$.scenario").value("confirmado"));

        Quote petr4 = market.nextTick(Instant.now()).stream()
                .filter(quote -> quote.symbol().equals("PETR4"))
                .findFirst()
                .orElseThrow();
        assertThat(petr4.price()).isCloseTo(38.50 * 1.04, within(1e-9));
    }

    @Test
    void rejectsUnknownScenario() throws Exception {
        mockMvc.perform(post("/api/demo/crash").param("symbol", "PETR4"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownSymbol() throws Exception {
        mockMvc.perform(post("/api/demo/alta").param("symbol", "XPTO3"))
                .andExpect(status().isBadRequest());
    }
}
