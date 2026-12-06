package com.soe.provider;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DemoScenarioTest {

    @Test
    void resolvesSlugIgnoringCase() {
        assertThat(DemoScenario.fromSlug("confirmado")).isEqualTo(DemoScenario.CONFIRMADO);
        assertThat(DemoScenario.fromSlug("Queda")).isEqualTo(DemoScenario.QUEDA);
    }

    @Test
    void rejectsUnknownSlug() {
        assertThatThrownBy(() -> DemoScenario.fromSlug("crash"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("crash");
    }
}
