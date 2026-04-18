package com.innowise.payment.service.impl;

import com.innowise.payment.client.RandomOrgClient;
import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.Payment;
import com.innowise.payment.entity.PaymentStatus;
import com.innowise.payment.kafka.dto.CreatePaymentEvent;
import com.innowise.payment.kafka.producer.PaymentKafkaProducer;
import com.innowise.payment.mapper.PaymentMapper;
import com.innowise.payment.repository.AggregationResult;
import com.innowise.payment.repository.PaymentRepository;
import com.innowise.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;
    private final PaymentMapper mapper;
    private final RandomOrgClient randomOrgClient;
    private final PaymentKafkaProducer paymentKafkaProducer;


    @Override
    public PaymentDto createPayment(CreatePaymentRequest request) {

        int randomNumber = randomOrgClient.getRandomNumber();
        PaymentStatus status = (randomNumber % 2 == 0) ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;


        Payment payment = mapper.toEntity(request);
        payment.setStatus(status);
        payment.setTimestamp(LocalDateTime.now());

        Payment saved = repository.save(payment);

        CreatePaymentEvent event = new CreatePaymentEvent(
                saved.getId(),
                saved.getOrderId(),
                saved.getUserId(),
                saved.getPaymentAmount(),
                saved.getStatus().name()
        );

        paymentKafkaProducer.sendCreatePaymentEvent(event);

        return mapper.toDto(saved);
    }

    @Override
    public List<PaymentDto> getByUserId(Long userId) {
        return repository.findByUserId(userId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<PaymentDto> getByOrderId(Long orderId) {
        return repository.findByOrderId(orderId)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public List<PaymentDto> getByStatus(PaymentStatus status) {
        return repository.findByStatus(status)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal getUserPaymentsTotal(Long userId, LocalDateTime from, LocalDateTime to) {

        return repository.getTotalByUserAndDateRange(userId, from, to)
                .stream()
                .findFirst()
                .map(AggregationResult::getTotal)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public BigDecimal getAllPaymentsTotal(LocalDateTime from, LocalDateTime to) {

        return repository.getTotalForAllUsers(from, to)
                .stream()
                .findFirst()
                .map(AggregationResult::getTotal)
                .orElse(BigDecimal.ZERO);
    }
}
