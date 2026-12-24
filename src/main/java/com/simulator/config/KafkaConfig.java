package com.simulator.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${simulator.kafka.topic:stock-price-updates}")
    private String topicName;

    @Value("${simulator.kafka.iot-topic:iot.simulator.events}")
    private String iotEventsTopic;

    @Bean
    public NewTopic stockPriceUpdatesTopic() {
        return TopicBuilder.name(topicName)
                .partitions(2)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic iotSimulatorEventsTopic() {
        return TopicBuilder.name(iotEventsTopic)
                .partitions(2)
                .replicas(1)
                .build();
    }
}
