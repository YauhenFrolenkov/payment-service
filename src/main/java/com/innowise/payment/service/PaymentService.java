package com.innowise.payment.service;

import com.innowise.payment.dto.CreatePaymentRequest;
import com.innowise.payment.dto.PaymentDto;
import com.innowise.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling payment operations including creation, retrieval and aggregation.
 */
public interface PaymentService {

    /**
     * Creates a payment and publishes a payment event to Kafka.
     */
    PaymentDto createPayment(CreatePaymentRequest request);
    List<PaymentDto> getByUserId(Long userId);
    List<PaymentDto> getByOrderId(Long orderId);
    List<PaymentDto> getByStatus(PaymentStatus status);
    BigDecimal getUserPaymentsTotal(Long userId, LocalDateTime from, LocalDateTime to);
    BigDecimal getAllPaymentsTotal(LocalDateTime from, LocalDateTime to);
}
