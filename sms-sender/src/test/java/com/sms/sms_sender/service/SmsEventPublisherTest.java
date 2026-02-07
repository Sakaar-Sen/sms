package com.sms.sms_sender.service;

import com.sms.sms_sender.models.KafkaEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmsEventPublisherTest {

    @Mock
    private KafkaTemplate<String, KafkaEvent> kafkaTemplate;

    private SmsEventPublisher smsEventPublisher;

    private static final String KAFKA_TOPIC = "test-sms-topic";

    @BeforeEach
    void setUp() {
        smsEventPublisher = new SmsEventPublisher(kafkaTemplate);
        // Set the topic via reflection since @Value won't work in unit tests
        try {
            var field = SmsEventPublisher.class.getDeclaredField("kafkaTopic");
            field.setAccessible(true);
            field.set(smsEventPublisher, KAFKA_TOPIC);
        } catch (Exception e) {
            fail("Failed to set kafkaTopic field");
        }
    }

    @Test
    void publish_Success_SendsEventToKafka() {
        // Arrange
        String phoneNumber = "+1234567890";
        String message = "Test message";
        KafkaEvent.Status status = KafkaEvent.Status.SUCCESS;

        CompletableFuture<Object> future = new CompletableFuture<>();
        future.complete(null); // Simulate successful send
        when(kafkaTemplate.send(eq(KAFKA_TOPIC), any(KafkaEvent.class)))
                .thenReturn((CompletableFuture) future);

        // Act
        smsEventPublisher.publish(phoneNumber, message, status);

        // Assert
        ArgumentCaptor<KafkaEvent> eventCaptor = ArgumentCaptor.forClass(KafkaEvent.class);
        verify(kafkaTemplate).send(eq(KAFKA_TOPIC), eventCaptor.capture());

        KafkaEvent capturedEvent = eventCaptor.getValue();
        assertEquals(phoneNumber, capturedEvent.getPhoneNumber());
        assertEquals(message, capturedEvent.getMessage());
        assertEquals(status, capturedEvent.getStatus());
    }

    @Test
    void publish_FailedStatus_SendsFailedEventToKafka() {
        // Arrange
        String phoneNumber = "+1234567890";
        String message = "Test message";
        KafkaEvent.Status status = KafkaEvent.Status.FAILED;

        CompletableFuture<Object> future = new CompletableFuture<>();
        future.complete(null);
        when(kafkaTemplate.send(eq(KAFKA_TOPIC), any(KafkaEvent.class)))
                .thenReturn((CompletableFuture) future);

        // Act
        smsEventPublisher.publish(phoneNumber, message, status);

        // Assert
        ArgumentCaptor<KafkaEvent> eventCaptor = ArgumentCaptor.forClass(KafkaEvent.class);
        verify(kafkaTemplate).send(eq(KAFKA_TOPIC), eventCaptor.capture());

        assertEquals(KafkaEvent.Status.FAILED, eventCaptor.getValue().getStatus());
    }

    @Test
    void publish_KafkaThrowsException_DoesNotPropagateException() {
        // Arrange
        String phoneNumber = "+1234567890";
        String message = "Test message";
        KafkaEvent.Status status = KafkaEvent.Status.SUCCESS;

        when(kafkaTemplate.send(eq(KAFKA_TOPIC), any(KafkaEvent.class)))
                .thenThrow(new RuntimeException("Kafka connection failed"));

        // Act & Assert - should not throw
        assertDoesNotThrow(() -> smsEventPublisher.publish(phoneNumber, message, status));
    }
}
