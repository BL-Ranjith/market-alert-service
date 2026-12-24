package com.simulator.kafka;

import com.simulator.dto.IoTSimulatorEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class IoTEventProducer {

    private static final Logger log = LoggerFactory.getLogger(IoTEventProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String iotEventsTopic;

    public IoTEventProducer(KafkaTemplate<String, Object> kafkaTemplate,
                            @Value("${simulator.kafka.iot-topic:iot.simulator.events}") String iotEventsTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.iotEventsTopic = iotEventsTopic;
    }

    public void publish(IoTSimulatorEvent event) {
        if (event == null || event.getDeviceId() == null) {
            return;
        }
        try {
            kafkaTemplate.send(iotEventsTopic, event.getDeviceId(), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Kafka broker unavailable while publishing IoT event {}: {}", event.getEventId(), ex.getMessage());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Failed to send IoT event {} to Kafka topic '{}': {}", event.getEventId(), iotEventsTopic, ex.getMessage());
        }
    }
}
