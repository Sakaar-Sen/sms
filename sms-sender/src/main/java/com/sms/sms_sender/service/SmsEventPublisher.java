package com.sms.sms_sender.service;

import com.sms.sms_sender.models.KafkaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class SmsEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(SmsEventPublisher.class);

    private final KafkaTemplate<String, KafkaEvent> kafkaTemplate;

    @Value("${sms.kafka.topic}")
    private String kafkaTopic;

    public SmsEventPublisher(KafkaTemplate<String, KafkaEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String phoneNumber, String message, KafkaEvent.Status status) {
        KafkaEvent event = new KafkaEvent(phoneNumber, message, status);
        try {
            kafkaTemplate.send(kafkaTopic, event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Kafka delivery failed for {}: {}", phoneNumber, ex.getMessage());
                        } else {
                            log.debug("Event published to Kafka: {}", status);
                        }
                    });
        } catch (Exception ex) {
            log.error("Failed to queue Kafka event for {}: {}", phoneNumber, ex.getMessage());
        }
    }
}
