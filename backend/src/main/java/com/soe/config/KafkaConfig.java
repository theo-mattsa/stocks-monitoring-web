package com.soe.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String QUOTES_TOPIC = "stock-quotes";
    public static final String MARKET_EVENTS_TOPIC = "market-events";

    @Bean
    NewTopic quotesTopic() {
        return topic(QUOTES_TOPIC);
    }

    @Bean
    NewTopic marketEventsTopic() {
        return topic(MARKET_EVENTS_TOPIC);
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name)
                .partitions(3)
                .replicas(3)
                .build();
    }
}
