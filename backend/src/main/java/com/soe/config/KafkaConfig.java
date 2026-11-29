package com.soe.config;

import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import com.soe.domain.Quote;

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

    @Bean
    ConcurrentKafkaListenerContainerFactory<String, Quote> quoteKafkaListenerContainerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {
        Map<String, Object> properties = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, "stocks-monitoring-quotes",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        JsonDeserializer<Quote> quoteDeserializer = new JsonDeserializer<>(Quote.class, false);
        quoteDeserializer.addTrustedPackages("com.soe.domain");

        ConcurrentKafkaListenerContainerFactory<String, Quote> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(new DefaultKafkaConsumerFactory<>(
                properties, new StringDeserializer(), quoteDeserializer));
        return factory;
    }

    private NewTopic topic(String name) {
        return TopicBuilder.name(name)
                .partitions(3)
                .replicas(3)
                .build();
    }
}
