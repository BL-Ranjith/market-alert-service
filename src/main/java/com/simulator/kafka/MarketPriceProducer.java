package com.simulator.kafka;

import com.simulator.dto.StockPriceDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MarketPriceProducer {

    private static final Logger log = LoggerFactory.getLogger(MarketPriceProducer.class);

    private final KafkaTemplate<String, StockPriceDto> kafkaTemplate;
    private final String topicName;

    public MarketPriceProducer(KafkaTemplate<String, StockPriceDto> kafkaTemplate,
                               @Value("${simulator.kafka.topic:stock-price-updates}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void publish(StockPriceDto dto) {
        if (dto == null || dto.getSymbol() == null) {
            return;
        }
        try {
            kafkaTemplate.send(topicName, dto.getSymbol(), dto)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka broker unavailable while publishing {}: {}", dto.getSymbol(), ex.getMessage());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Failed to send {} to Kafka topic '{}': {}", dto.getSymbol(), topicName, ex.getMessage());
        }
    }

    public void publishAll(List<StockPriceDto> updates) {
        for (StockPriceDto dto : updates) {
            publish(dto);
        }
        log.debug("Published {} simulated stock price updates to Kafka topic '{}'", updates.size(), topicName);
    }
}
