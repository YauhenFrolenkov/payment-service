package com.innowise.payment.kafka.producer;

import com.innowise.payment.kafka.constants.KafkaTopics;
import com.innowise.payment.kafka.dto.CreatePaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentKafkaProducer {

    private final KafkaTemplate<String, CreatePaymentEvent> kafkaTemplate;

    public void sendCreatePaymentEvent(CreatePaymentEvent event) {
        log.info("Sending CREATE_PAYMENT event: {}", event);

        kafkaTemplate.send(KafkaTopics.CREATE_PAYMENT, event.getPaymentId(), event);
    }
}
