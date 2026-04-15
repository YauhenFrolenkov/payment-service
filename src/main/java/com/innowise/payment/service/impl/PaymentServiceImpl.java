package com.innowise.payment.service.impl;

import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.Payment;
import com.innowise.payment.entity.PaymentStatus;
import com.innowise.payment.mapper.PaymentMapper;
import com.innowise.payment.repository.PaymentRepository;
import com.innowise.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;
    private final PaymentMapper mapper;

    @Override
    public PaymentDto createPayment(CreatePaymentRequest request) {
        Payment payment = mapper.toEntity(request);
        payment.setTimestamp(LocalDateTime.now());

        Payment saved = repository.save(payment);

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
}
