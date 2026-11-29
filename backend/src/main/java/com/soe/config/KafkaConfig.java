package com.soe.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String QUOTES_TOPIC = "stock-quotes";

    @Bean
    NewTopic quotesTopic() {
        return TopicBuilder.name(QUOTES_TOPIC)
                .partitions(3)
                .replicas(3)
                .build();
    }
}
